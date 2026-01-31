-- 添加 best.pt 和 last.pt 两个模型
-- best.pt 作为第一个模型（默认模型）
-- last.pt 作为第二个模型

use yu_picture;

-- 清空现有数据（可选，谨慎使用）
-- DELETE FROM ai_model WHERE is_delete = 0;

-- 插入第一个模型：best.pt（默认模型）
INSERT INTO ai_model (model_name, model_version, model_type, model_path, class_count, class_labels, description, status, is_default)
VALUES (
    '植物病害识别模型（最佳）',
    'v1.0-best',
    'classification',
    'best.pt',
    38,
    '["Apple___Apple_scab", "Apple___Black_rot", "Apple___Cedar_apple_rust", "Apple___healthy", "Blueberry___healthy", "Cherry_(including_sour)___Powdery_mildew", "Cherry_(including_sour)___healthy", "Corn_(maize)___Cercospora_leaf_spot Gray_leaf_spot", "Corn_(maize)___Common_rust_", "Corn_(maize)___Northern_Leaf_Blight", "Corn_(maize)___healthy", "Grape___Black_rot", "Grape___Esca_(Black_Measles)", "Grape___Leaf_blight_(Isariopsis_Leaf_Spot)", "Grape___healthy", "Orange___Haunglongbing_(Citrus_greening)", "Peach___Bacterial_spot", "Peach___healthy", "Pepper,_bell___Bacterial_spot", "Pepper,_bell___healthy", "Potato___Early_blight", "Potato___Late_blight", "Potato___healthy", "Raspberry___healthy", "Soybean___healthy", "Squash___Powdery_mildew", "Strawberry___Leaf_scorch", "Strawberry___healthy", "Tomato___Bacterial_spot", "Tomato___Early_blight", "Tomato___Late_blight", "Tomato___Leaf_Mold", "Tomato___Septoria_leaf_spot", "Tomato___Spider_mites Two-spotted_spider_mite", "Tomato___Target_Spot", "Tomato___Tomato_Yellow_Leaf_Curl_Virus", "Tomato___Tomato_mosaic_virus", "Tomato___healthy"]',
    '基于 PlantVillage 数据集训练的最佳模型（best.pt），支持38种植物病害分类，识别精度高，推理速度快。',
    1,
    1
) ON DUPLICATE KEY UPDATE 
    model_name = VALUES(model_name),
    model_path = VALUES(model_path),
    description = VALUES(description),
    status = VALUES(status),
    is_default = VALUES(is_default);

-- 插入第二个模型：last.pt
INSERT INTO ai_model (model_name, model_version, model_type, model_path, class_count, class_labels, description, status, is_default)
VALUES (
    '植物病害识别模型（最新）',
    'v1.1-last',
    'classification',
    'last.pt',
    38,
    '["Apple___Apple_scab", "Apple___Black_rot", "Apple___Cedar_apple_rust", "Apple___healthy", "Blueberry___healthy", "Cherry_(including_sour)___Powdery_mildew", "Cherry_(including_sour)___healthy", "Corn_(maize)___Cercospora_leaf_spot Gray_leaf_spot", "Corn_(maize)___Common_rust_", "Corn_(maize)___Northern_Leaf_Blight", "Corn_(maize)___healthy", "Grape___Black_rot", "Grape___Esca_(Black_Measles)", "Grape___Leaf_blight_(Isariopsis_Leaf_Spot)", "Grape___healthy", "Orange___Haunglongbing_(Citrus_greening)", "Peach___Bacterial_spot", "Peach___healthy", "Pepper,_bell___Bacterial_spot", "Pepper,_bell___healthy", "Potato___Early_blight", "Potato___Late_blight", "Potato___healthy", "Raspberry___healthy", "Soybean___healthy", "Squash___Powdery_mildew", "Strawberry___Leaf_scorch", "Strawberry___healthy", "Tomato___Bacterial_spot", "Tomato___Early_blight", "Tomato___Late_blight", "Tomato___Leaf_Mold", "Tomato___Septoria_leaf_spot", "Tomato___Spider_mites Two-spotted_spider_mite", "Tomato___Target_Spot", "Tomato___Tomato_Yellow_Leaf_Curl_Virus", "Tomato___Tomato_mosaic_virus", "Tomato___healthy"]',
    '基于 PlantVillage 数据集训练的最新模型（last.pt），支持38种植物病害分类，使用最新训练参数，可能包含更多优化。',
    1,
    0
) ON DUPLICATE KEY UPDATE 
    model_name = VALUES(model_name),
    model_path = VALUES(model_path),
    description = VALUES(description),
    status = VALUES(status),
    is_default = VALUES(is_default);

-- 确保只有一个默认模型（将其他模型的is_default设为0）
UPDATE ai_model 
SET is_default = 0 
WHERE model_path != 'best.pt' AND is_delete = 0;

-- 查询已添加的模型
SELECT 
    id, 
    model_name, 
    model_version, 
    model_path,
    status, 
    is_default, 
    create_time 
FROM ai_model 
WHERE is_delete = 0 
ORDER BY is_default DESC, create_time ASC;






