package com.yupi.yupicturebackend.manager.treatment;

import cn.hutool.core.io.resource.ResourceUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.yupi.yupicturebackend.model.vo.DiagnosisVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 防治建议管理器
 * 根据诊断结果提供防治建议和中文标签
 */
@Slf4j
@Component
public class TreatmentSuggestionManager {

    /**
     * 防治建议配置（从JSON文件加载）
     */
    private Map<String, List<DiagnosisVO.TreatmentSuggestion>> treatmentMap = new HashMap<>();

    /**
     * 中文标签映射（英文标签 -> 中文标签）
     */
    private Map<String, String> labelCnMap = new HashMap<>();

    /**
     * 初始化，加载防治建议配置
     */
    @PostConstruct
    public void init() {
        try {
            // 从resources目录加载配置
            String json = ResourceUtil.readUtf8Str("biz/treatmentSuggestions.json");
            JSONObject config = JSONUtil.parseObj(json);
            
            // 解析每个病害的防治建议
            for (String diseaseLabel : config.keySet()) {
                Object value = config.get(diseaseLabel);
                
                if (value instanceof JSONObject) {
                    // 新格式：包含 cn 和 suggestions
                    JSONObject diseaseObj = (JSONObject) value;
                    
                    // 获取中文名称
                    String cnLabel = diseaseObj.getStr("cn");
                    if (cnLabel != null) {
                        labelCnMap.put(diseaseLabel, cnLabel);
                    }
                    
                    // 获取防治建议
                    JSONArray suggestionsJson = diseaseObj.getJSONArray("suggestions");
                    if (suggestionsJson != null) {
                        List<DiagnosisVO.TreatmentSuggestion> suggestions = parseSuggestions(suggestionsJson);
                        treatmentMap.put(diseaseLabel, suggestions);
                    }
                } else if (value instanceof JSONArray) {
                    // 旧格式：直接是建议数组
                    List<DiagnosisVO.TreatmentSuggestion> suggestions = parseSuggestions((JSONArray) value);
                    treatmentMap.put(diseaseLabel, suggestions);
                }
            }
            
            log.info("防治建议配置加载成功，共{}种病害，{}个中文标签", treatmentMap.size(), labelCnMap.size());
        } catch (Exception e) {
            log.warn("加载防治建议配置失败，将使用默认建议", e);
            initDefaultSuggestions();
        }
    }

    /**
     * 解析建议数组
     */
    private List<DiagnosisVO.TreatmentSuggestion> parseSuggestions(JSONArray suggestionsJson) {
        List<DiagnosisVO.TreatmentSuggestion> suggestions = new ArrayList<>();
        for (int i = 0; i < suggestionsJson.size(); i++) {
            JSONObject suggestionJson = suggestionsJson.getJSONObject(i);
            DiagnosisVO.TreatmentSuggestion suggestion = new DiagnosisVO.TreatmentSuggestion();
            suggestion.setType(suggestionJson.getStr("type"));
            suggestion.setTitle(suggestionJson.getStr("title"));
            suggestion.setContent(suggestionJson.getStr("content"));
            suggestion.setPriority(suggestionJson.getInt("priority", 2));
            suggestions.add(suggestion);
        }
        return suggestions;
    }

    /**
     * 初始化默认建议（当配置文件不存在时使用）
     */
    private void initDefaultSuggestions() {
        // 添加默认的中文标签映射
        labelCnMap.put("Apple___Apple_scab", "苹果黑星病");
        labelCnMap.put("Apple___Black_rot", "苹果黑腐病");
        labelCnMap.put("Apple___Cedar_apple_rust", "苹果雪松锈病");
        labelCnMap.put("Apple___healthy", "苹果健康");
        labelCnMap.put("Tomato___Early_blight", "番茄早疫病");
        labelCnMap.put("Tomato___Late_blight", "番茄晚疫病");
        labelCnMap.put("Tomato___healthy", "番茄健康");
        labelCnMap.put("Corn_(maize)___Common_rust_", "玉米普通锈病");
        labelCnMap.put("Corn_(maize)___healthy", "玉米健康");
        labelCnMap.put("Potato___Early_blight", "马铃薯早疫病");
        labelCnMap.put("Potato___Late_blight", "马铃薯晚疫病");
        labelCnMap.put("Potato___healthy", "马铃薯健康");
    }

    /**
     * 获取中文标签
     *
     * @param resultLabel 英文标签
     * @return 中文标签，如果没有找到则返回原标签
     */
    public String getLabelCn(String resultLabel) {
        if (resultLabel == null) {
            return null;
        }
        
        // 直接匹配
        String cnLabel = labelCnMap.get(resultLabel);
        if (cnLabel != null) {
            return cnLabel;
        }
        
        // 尝试模糊匹配（处理可能的空格或下划线差异）
        for (Map.Entry<String, String> entry : labelCnMap.entrySet()) {
            if (entry.getKey().equalsIgnoreCase(resultLabel) ||
                entry.getKey().replace(" ", "_").equalsIgnoreCase(resultLabel.replace(" ", "_"))) {
                return entry.getValue();
            }
        }
        
        // 如果标签包含 "healthy"，返回健康状态
        if (resultLabel.toLowerCase().contains("healthy")) {
            // 提取植物名称
            String plantName = resultLabel.split("___")[0].replace("_", " ");
            return plantName + " 健康";
        }
        
        // 返回原标签
        return resultLabel;
    }

    /**
     * 根据诊断结果获取防治建议
     *
     * @param resultLabel 诊断结果标签
     * @return 防治建议列表
     */
    public List<DiagnosisVO.TreatmentSuggestion> getTreatmentSuggestions(String resultLabel) {
        if (resultLabel == null) {
            return new ArrayList<>();
        }

        // 直接匹配
        List<DiagnosisVO.TreatmentSuggestion> suggestions = treatmentMap.get(resultLabel);
        if (suggestions != null && !suggestions.isEmpty()) {
            return suggestions;
        }

        // 模糊匹配（如果标签包含下划线，尝试匹配前缀）
        if (resultLabel.contains("___")) {
            String prefix = resultLabel.split("___")[0];
            for (Map.Entry<String, List<DiagnosisVO.TreatmentSuggestion>> entry : treatmentMap.entrySet()) {
                if (entry.getKey().startsWith(prefix + "___")) {
                    return entry.getValue();
                }
            }
        }

        // 如果都没有匹配到，返回通用建议
        return getDefaultSuggestions(resultLabel);
    }

    /**
     * 获取默认建议
     *
     * @param resultLabel 诊断结果标签
     * @return 默认建议列表
     */
    private List<DiagnosisVO.TreatmentSuggestion> getDefaultSuggestions(String resultLabel) {
        List<DiagnosisVO.TreatmentSuggestion> suggestions = new ArrayList<>();
        
        // 判断是否健康
        if (resultLabel != null && resultLabel.toLowerCase().contains("healthy")) {
            DiagnosisVO.TreatmentSuggestion suggestion = new DiagnosisVO.TreatmentSuggestion();
            suggestion.setType("prevention");
            suggestion.setTitle("保持健康");
            suggestion.setContent("植物状态良好，继续保持当前的管理方式，定期浇水施肥，注意通风和光照。");
            suggestion.setPriority(3);
            suggestions.add(suggestion);
            return suggestions;
        }
        
        DiagnosisVO.TreatmentSuggestion suggestion1 = new DiagnosisVO.TreatmentSuggestion();
        suggestion1.setType("prevention");
        suggestion1.setTitle("预防措施");
        suggestion1.setContent("保持植物生长环境清洁，定期检查植物健康状况，及时发现问题。合理浇水施肥，避免过度潮湿。");
        suggestion1.setPriority(1);
        suggestions.add(suggestion1);

        DiagnosisVO.TreatmentSuggestion suggestion2 = new DiagnosisVO.TreatmentSuggestion();
        suggestion2.setType("treatment");
        suggestion2.setTitle("治疗建议");
        suggestion2.setContent("建议咨询专业农业技术人员，根据具体情况采取相应的治疗措施。可使用广谱杀菌剂进行预防性喷施。");
        suggestion2.setPriority(2);
        suggestions.add(suggestion2);

        return suggestions;
    }
}
