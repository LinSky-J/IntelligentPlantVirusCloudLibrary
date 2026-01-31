"""
PyTorch模型推理服务(加载训练好的模型记性训练，然后进行叶片病毒的识别)
用于接收Java后端请求，调用.pt模型进行植物叶片病毒分类
使用预先训练好的 YOLOv8 分类模型
"""
from flask import Flask, request, jsonify
from werkzeug.utils import secure_filename
import os
import json
import time
from pathlib import Path

app = Flask(__name__)

# 配置
UPLOAD_FOLDER = './uploads'
ALLOWED_EXTENSIONS = {'png', 'jpg', 'jpeg', 'webp', 'JPG', 'PNG', 'JPEG'}
MODEL_BASE_PATH = '../local_models'  # 相对于 python_service 目录

# 确保上传目录存在
os.makedirs(UPLOAD_FOLDER, exist_ok=True)

# 模型缓存
model_cache = {}


def allowed_file(filename):
    """检查文件扩展名是否允许"""
    return '.' in filename and filename.rsplit('.', 1)[1].lower() in {'png', 'jpg', 'jpeg', 'webp'}


def load_model(model_path):
    """加载模型 - 支持 YOLOv8"""
    if model_path in model_cache:
        return model_cache[model_path]
    
    full_path = os.path.join(MODEL_BASE_PATH, model_path)
    full_path = os.path.abspath(full_path)
    
    print(f"尝试加载模型: {full_path}")
    
    if not os.path.exists(full_path):
        raise FileNotFoundError(f"模型文件不存在: {full_path}")
    
    try:
        # 尝试使用 YOLOv8 加载
        from ultralytics import YOLO
        model = YOLO(full_path)
        model_cache[model_path] = {'type': 'yolo', 'model': model}
        print(f"成功加载 YOLOv8 模型: {model_path}")
        return model_cache[model_path]
    except ImportError:
        print("ultralytics 未安装，尝试使用标准 PyTorch 加载")
    except Exception as e:
        print(f"YOLOv8 加载失败: {e}，尝试使用标准 PyTorch 加载")
    
    # 使用标准 PyTorch 加载
    try:
        import torch
        import torchvision.transforms as transforms
        
        model = torch.load(full_path, map_location='cpu')
        if hasattr(model, 'eval'):
            model.eval()
        model_cache[model_path] = {'type': 'pytorch', 'model': model}
        print(f"成功加载 PyTorch 模型: {model_path}")
        return model_cache[model_path]
    except Exception as e:
        raise Exception(f"加载模型失败: {str(e)}")


def predict_yolo(model_info, image_path, class_labels):
    """使用 YOLOv8 进行预测"""
    model = model_info['model']
    
    # 执行推理
    results = model(image_path, verbose=False)
    
    # 获取分类结果
    result = results[0]
    
    if hasattr(result, 'probs') and result.probs is not None:
        # 分类模型结果
        probs = result.probs
        top1_idx = probs.top1
        top1_conf = probs.top1conf.item()
        all_probs = probs.data.tolist()
        
        # 获取标签
        if hasattr(result, 'names') and result.names:
            label = result.names.get(top1_idx, f"class_{top1_idx}")
        elif top1_idx < len(class_labels):
            label = class_labels[top1_idx]
        else:
            label = f"class_{top1_idx}"
        
        # 构建所有概率字典
        all_probs_dict = {}
        names = result.names if hasattr(result, 'names') and result.names else {}
        for i, prob in enumerate(all_probs):
            if i in names:
                label_name = names[i]
            elif i < len(class_labels):
                label_name = class_labels[i]
            else:
                label_name = f"class_{i}"
            all_probs_dict[label_name] = float(prob)
        
        return {
            'label': label,
            'confidence': float(top1_conf),
            'all_probabilities': all_probs_dict
        }
    else:
        # 检测模型结果（取置信度最高的检测结果）
        if len(result.boxes) > 0:
            boxes = result.boxes
            best_idx = boxes.conf.argmax().item()
            best_conf = boxes.conf[best_idx].item()
            best_cls = int(boxes.cls[best_idx].item())
            
            if hasattr(result, 'names') and result.names:
                label = result.names.get(best_cls, f"class_{best_cls}")
            elif best_cls < len(class_labels):
                label = class_labels[best_cls]
            else:
                label = f"class_{best_cls}"
            
            return {
                'label': label,
                'confidence': float(best_conf),
                'all_probabilities': {label: float(best_conf)}
            }
        else:
            return {
                'label': '未检测到目标',
                'confidence': 0.0,
                'all_probabilities': {}
            }


def predict_pytorch(model_info, image_path, class_labels):
    """使用标准 PyTorch 进行预测"""
    import torch
    import torchvision.transforms as transforms
    from PIL import Image
    
    model = model_info['model']
    
    # 预处理图片
    transform = transforms.Compose([
        transforms.Resize((224, 224)),
        transforms.ToTensor(),
        transforms.Normalize(mean=[0.485, 0.456, 0.406], std=[0.229, 0.224, 0.225])
    ])
    
    image = Image.open(image_path).convert('RGB')
    image_tensor = transform(image).unsqueeze(0)
    
    # 执行预测
    with torch.no_grad():
        outputs = model(image_tensor)
        probabilities = torch.softmax(outputs, dim=1)
        confidence, predicted = torch.max(probabilities, 1)
        all_probs = probabilities[0].tolist()
    
    predicted_idx = predicted.item()
    label = class_labels[predicted_idx] if predicted_idx < len(class_labels) else f"class_{predicted_idx}"
    
    # 构建所有概率字典
    all_probs_dict = {}
    for i, prob in enumerate(all_probs):
        label_name = class_labels[i] if i < len(class_labels) else f"class_{i}"
        all_probs_dict[label_name] = float(prob)
    
    return {
        'label': label,
        'confidence': float(confidence.item()),
        'all_probabilities': all_probs_dict
    }


@app.route('/predict', methods=['POST'])
def predict_image():
    """预测接口"""
    try:
        # 检查文件
        if 'file' not in request.files:
            return jsonify({'success': False, 'error': '没有上传文件'}), 400
        
        file = request.files['file']
        if file.filename == '':
            return jsonify({'success': False, 'error': '文件名为空'}), 400
        
        if not allowed_file(file.filename):
            return jsonify({'success': False, 'error': '不支持的文件格式'}), 400
        
        # 获取模型路径
        model_path = request.form.get('model_path', 'best.pt')
        
        # 保存上传的文件
        filename = secure_filename(file.filename)
        # 添加时间戳避免文件名冲突
        timestamp = int(time.time() * 1000)
        filename = f"{timestamp}_{filename}"
        file_path = os.path.join(UPLOAD_FOLDER, filename)
        file.save(file_path)
        
        print(f"收到预测请求，图片: {filename}, 模型: {model_path}")
        
        try:
            # 加载模型
            model_info = load_model(model_path)
            
            # 获取类别标签
            class_labels = get_class_labels(model_path)
            
            # 执行预测
            start_time = time.time()
            
            if model_info['type'] == 'yolo':
                prediction = predict_yolo(model_info, file_path, class_labels)
            else:
                prediction = predict_pytorch(model_info, file_path, class_labels)
            
            processing_time = int((time.time() - start_time) * 1000)
            
            # 返回结果
            result = {
                'label': prediction['label'],
                'confidence': prediction['confidence'],
                'processing_time': processing_time,
                'all_probabilities': prediction['all_probabilities']
            }
            
            print(f"预测完成: {result['label']} ({result['confidence']:.4f})")
            
            return jsonify({
                'success': True,
                'result': result
            })
            
        finally:
            # 清理临时文件
            if os.path.exists(file_path):
                os.remove(file_path)
                
    except Exception as e:
        import traceback
        traceback.print_exc()
        return jsonify({
            'success': False,
            'error': str(e)
        }), 500


def get_class_labels(model_path):
    """获取类别标签列表"""
    # 从JSON文件读取
    labels_file = os.path.join(MODEL_BASE_PATH, 'class_labels.json')
    if os.path.exists(labels_file):
        with open(labels_file, 'r', encoding='utf-8') as f:
            return json.load(f)
    
    # 默认标签（植物病害分类）
    return [
        "Apple___Apple_scab", "Apple___Black_rot", "Apple___Cedar_apple_rust", "Apple___healthy",
        "Blueberry___healthy", "Cherry_(including_sour)___Powdery_mildew", "Cherry_(including_sour)___healthy",
        "Corn_(maize)___Cercospora_leaf_spot Gray_leaf_spot", "Corn_(maize)___Common_rust_",
        "Corn_(maize)___Northern_Leaf_Blight", "Corn_(maize)___healthy", "Grape___Black_rot",
        "Grape___Esca_(Black_Measles)", "Grape___Leaf_blight_(Isariopsis_Leaf_Spot)", "Grape___healthy",
        "Orange___Haunglongbing_(Citrus_greening)", "Peach___Bacterial_spot", "Peach___healthy",
        "Pepper,_bell___Bacterial_spot", "Pepper,_bell___healthy", "Potato___Early_blight",
        "Potato___Late_blight", "Potato___healthy", "Raspberry___healthy", "Soybean___healthy",
        "Squash___Powdery_mildew", "Strawberry___Leaf_scorch", "Strawberry___healthy",
        "Tomato___Bacterial_spot", "Tomato___Early_blight", "Tomato___Late_blight",
        "Tomato___Leaf_Mold", "Tomato___Septoria_leaf_spot", "Tomato___Spider_mites Two-spotted_spider_mite",
        "Tomato___Target_Spot", "Tomato___Tomato_Yellow_Leaf_Curl_Virus", "Tomato___Tomato_mosaic_virus",
        "Tomato___healthy"
    ]


@app.route('/health', methods=['GET'])
def health():
    """健康检查接口"""
    return jsonify({'status': 'ok', 'message': 'PyTorch推理服务运行正常'})


@app.route('/models', methods=['GET'])
def list_models():
    """列出可用的模型"""
    models = []
    if os.path.exists(MODEL_BASE_PATH):
        for f in os.listdir(MODEL_BASE_PATH):
            if f.endswith('.pt'):
                models.append(f)
    return jsonify({'models': models})


if __name__ == '__main__':
    print("=" * 50)
    print("植物病害识别推理服务")
    print(f"模型目录: {os.path.abspath(MODEL_BASE_PATH)}")
    print("=" * 50)
    
    # 检查模型文件
    if os.path.exists(MODEL_BASE_PATH):
        models = [f for f in os.listdir(MODEL_BASE_PATH) if f.endswith('.pt')]
        if models:
            print(f"发现模型文件: {models}")
        else:
            print("警告: 未找到 .pt 模型文件")
    else:
        print(f"警告: 模型目录不存在 {MODEL_BASE_PATH}")
    
    print("=" * 50)
    print("启动服务...")
    app.run(host='0.0.0.0', port=5000, debug=False)
