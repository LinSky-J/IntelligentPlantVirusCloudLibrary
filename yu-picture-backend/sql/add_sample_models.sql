-- 添加示例 AI 模型数据
-- 可根据实际训练的模型修改

use yu_picture;

-- 清空现有数据（可选，谨慎使用）
-- DELETE FROM ai_model WHERE is_delete = 0;

-- 插入默认通用模型
INSERT INTO ai_model (model_name, model_version, model_type, model_path, class_count, class_labels, description, status, is_default)
VALUES (
    '植物病害通用模型',
    'v1.0',
    'classification',
    'best.pt',
    38,
    '["Apple___Apple_scab", "Apple___Black_rot", "Apple___Cedar_apple_rust", "Apple___healthy", "Blueberry___healthy", "Cherry_(including_sour)___Powdery_mildew", "Cherry_(including_sour)___healthy", "Corn_(maize)___Cercospora_leaf_spot Gray_leaf_spot", "Corn_(maize)___Common_rust_", "Corn_(maize)___Northern_Leaf_Blight", "Corn_(maize)___healthy", "Grape___Black_rot", "Grape___Esca_(Black_Measles)", "Grape___Leaf_blight_(Isariopsis_Leaf_Spot)", "Grape___healthy", "Orange___Haunglongbing_(Citrus_greening)", "Peach___Bacterial_spot", "Peach___healthy", "Pepper,_bell___Bacterial_spot", "Pepper,_bell___healthy", "Potato___Early_blight", "Potato___Late_blight", "Potato___healthy", "Raspberry___healthy", "Soybean___healthy", "Squash___Powdery_mildew", "Strawberry___Leaf_scorch", "Strawberry___healthy", "Tomato___Bacterial_spot", "Tomato___Early_blight", "Tomato___Late_blight", "Tomato___Leaf_Mold", "Tomato___Septoria_leaf_spot", "Tomato___Spider_mites Two-spotted_spider_mite", "Tomato___Target_Spot", "Tomato___Tomato_Yellow_Leaf_Curl_Virus", "Tomato___Tomato_mosaic_virus", "Tomato___healthy"]',
    '基于 PlantVillage 数据集训练的植物病害识别模型，支持38种植物病害分类，是系统推荐的默认模型。',
    1,
    1
) ON DUPLICATE KEY UPDATE 
    model_name = VALUES(model_name),
    description = VALUES(description),
    is_default = VALUES(is_default);

-- 插入番茄专用模型（示例）
INSERT INTO ai_model (model_name, model_version, model_type, model_path, class_count, class_labels, description, status, is_default)
VALUES (
    '番茄病害专用模型',
    'v1.1-tomato',
    'classification',
    'tomato_model.pt',
    10,
    '["Tomato___Bacterial_spot", "Tomato___Early_blight", "Tomato___Late_blight", "Tomato___Leaf_Mold", "Tomato___Septoria_leaf_spot", "Tomato___Spider_mites Two-spotted_spider_mite", "Tomato___Target_Spot", "Tomato___Tomato_Yellow_Leaf_Curl_Virus", "Tomato___Tomato_mosaic_virus", "Tomato___healthy"]',
    '专门针对番茄病害进行优化的模型，识别精度更高，仅支持番茄相关病害识别。',
    0,  -- 暂时禁用，需要上传对应模型文件后启用
    0
) ON DUPLICATE KEY UPDATE 
    model_name = VALUES(model_name),
    description = VALUES(description);

-- 插入高精度模型（示例）
INSERT INTO ai_model (model_name, model_version, model_type, model_path, class_count, class_labels, description, status, is_default)
VALUES (
    '高精度增强模型',
    'v2.0-enhanced',
    'classification',
    'last.pt',
    38,
    '["Apple___Apple_scab", "Apple___Black_rot", "Apple___Cedar_apple_rust", "Apple___healthy", "Blueberry___healthy", "Cherry_(including_sour)___Powdery_mildew", "Cherry_(including_sour)___healthy", "Corn_(maize)___Cercospora_leaf_spot Gray_leaf_spot", "Corn_(maize)___Common_rust_", "Corn_(maize)___Northern_Leaf_Blight", "Corn_(maize)___healthy", "Grape___Black_rot", "Grape___Esca_(Black_Measles)", "Grape___Leaf_blight_(Isariopsis_Leaf_Spot)", "Grape___healthy", "Orange___Haunglongbing_(Citrus_greening)", "Peach___Bacterial_spot", "Peach___healthy", "Pepper,_bell___Bacterial_spot", "Pepper,_bell___healthy", "Potato___Early_blight", "Potato___Late_blight", "Potato___healthy", "Raspberry___healthy", "Soybean___healthy", "Squash___Powdery_mildew", "Strawberry___Leaf_scorch", "Strawberry___healthy", "Tomato___Bacterial_spot", "Tomato___Early_blight", "Tomato___Late_blight", "Tomato___Leaf_Mold", "Tomato___Septoria_leaf_spot", "Tomato___Spider_mites Two-spotted_spider_mite", "Tomato___Target_Spot", "Tomato___Tomato_Yellow_Leaf_Curl_Virus", "Tomato___Tomato_mosaic_virus", "Tomato___healthy"]',
    '使用数据增强和更多训练轮次优化的模型，识别准确率更高，但推理速度稍慢。',
    1,
    0
) ON DUPLICATE KEY UPDATE 
    model_name = VALUES(model_name),
    description = VALUES(description);

-- 查询已添加的模型
SELECT id, model_name, model_version, status, is_default, create_time 
FROM ai_model 
WHERE is_delete = 0 
ORDER BY is_default DESC, create_time DESC;






