# PyTorch模型推理服务

## 功能说明
这是一个Flask服务，用于接收Java后端的图片上传请求，调用训练好的.pt模型进行植物叶片病毒分类。

## 安装依赖

```bash
pip install -r requirements.txt
```

## 配置

1. 将训练好的.pt模型文件放在 `local_models` 目录下
2. 根据你的模型调整 `app.py` 中的预处理和预测逻辑
3. 创建 `class_labels.json` 文件，包含类别标签列表

## 启动服务

```bash
python app.py
```

服务将在 `http://localhost:5000` 启动

## API接口

### 1. 预测接口
- **URL**: `/predict`
- **方法**: POST
- **参数**:
  - `file`: 图片文件（multipart/form-data）
  - `model_path`: 模型路径（可选，默认best.pt）
- **返回**:
```json
{
  "success": true,
  "result": {
    "label": "Tomato___Early_blight",
    "confidence": 0.95,
    "processing_time": 150,
    "all_probabilities": {
      "健康": 0.01,
      "Tomato___Early_blight": 0.95,
      ...
    }
  }
}
```

### 2. 健康检查
- **URL**: `/health`
- **方法**: GET

## 注意事项

1. 根据你的模型类型（YOLO、ResNet等）调整预处理和预测代码
2. 确保模型输入尺寸与预处理一致
3. 根据实际类别数量调整 `get_class_labels` 方法
4. 生产环境建议使用 gunicorn 部署








