package org.jeecg.modules.system.controller;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.es.JeecgElasticsearchTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

/**
 * 统一发现
 */
@Slf4j
@RestController
@RequestMapping("/sys/discovery")
public class UnifiedDiscoveryController {

    @Autowired
    private JeecgElasticsearchTemplate esTemplate;

    @GetMapping("/search")
    public Result<JSONObject> search(@RequestParam(name = "keyword", defaultValue = "红楼梦") String keyword,
                                 @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                 @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        Result<JSONObject> result = new Result<>();
        try {
            // 构造DSL查询条件
            JSONObject queryObject = new JSONObject();
            
            // 分页参数
            queryObject.put("size", pageSize);
            queryObject.put("from", (pageNo - 1) * pageSize);
            queryObject.put("track_total_hits", true);
            
            // _source 字段
            JSONArray sourceFields = new JSONArray();
            sourceFields.add("resource_ztbxctm");
            sourceFields.add("resource_ztm");
            sourceFields.add("resource_qttmxx");
            sourceFields.add("resource_ztbxcfjbs");
            sourceFields.add("resource_ztbxcfjtm");
            sourceFields.add("resource_blztm");
            sourceFields.add("resource_blqttmxx");
            sourceFields.add("resource_zrz");
            sourceFields.add("resource_zrfs");
            sourceFields.add("resource_isbn");
            sourceFields.add("resource_cbz");
            sourceFields.add("resource_cbrq");
            sourceFields.add("resource_zgtsgflf");
            sourceFields.add("resource_cbsm");
            sourceFields.add("resource_cbtm");
            sourceFields.add("resource_fscbbh");
            sourceFields.add("resource_fscbtm");
            sourceFields.add("resource_cbjqxhbs");
            queryObject.put("_source", sourceFields);

            // query
            JSONObject query = new JSONObject();
            JSONObject bool = new JSONObject();
            
            // filter
            JSONArray filter = new JSONArray();
            JSONObject filter1 = new JSONObject();
            JSONObject term1 = new JSONObject();
            term1.put("resource_disable", 0);
            filter1.put("term", term1);
            filter.add(filter1);

            JSONObject filter2 = new JSONObject();
            JSONObject term2 = new JSONObject();
            term2.put("resource_sta", 0);
            filter2.put("term", term2);
            filter.add(filter2);

            JSONObject filter3 = new JSONObject();
            JSONObject term3 = new JSONObject();
            term3.put("resource_type", 1);
            filter3.put("term", term3);
            filter.add(filter3);
            bool.put("filter", filter);

            // should
            JSONArray should = new JSONArray();
            
            // 1. 精确命中
            JSONObject should1 = new JSONObject();
            JSONObject term4 = new JSONObject();
            JSONObject keywordVal = new JSONObject();
            keywordVal.put("value", keyword);
            keywordVal.put("boost", 80);
            term4.put("resource_ztm.keyword", keywordVal);
            should1.put("term", term4);
            should.add(should1);

            // 2. 准精确
            JSONObject should2 = new JSONObject();
            JSONObject matchPhrase = new JSONObject();
            JSONObject smartPhrase = new JSONObject();
            smartPhrase.put("query", keyword);
            smartPhrase.put("slop", 0);
            smartPhrase.put("boost", 20);
            matchPhrase.put("resource_ztm.smart", smartPhrase);
            should2.put("match_phrase", matchPhrase);
            should.add(should2);

            // 3. 前方一致
            JSONObject should3 = new JSONObject();
            JSONObject matchPhrasePrefix = new JSONObject();
            JSONObject prefix = new JSONObject();
            prefix.put("query", keyword);
            prefix.put("max_expansions", 50);
            prefix.put("boost", 5);
            matchPhrasePrefix.put("resource_ztm.prefix", prefix);
            should3.put("match_phrase_prefix", matchPhrasePrefix);
            should.add(should3);

            // 4. 模糊兜底
            JSONObject should4 = new JSONObject();
            JSONObject multiMatch = new JSONObject();
            multiMatch.put("query", keyword);
            JSONArray fields = new JSONArray();
            fields.add("resource_qttmxx.smart^2");
            fields.add("resource_ztbxcfjbs.smart^2");
            fields.add("resource_ztbxctm.smart^2");
            fields.add("resource_blztm.smart^2");
            fields.add("resource_ztm.smart^5");
            fields.add("resource_blztm.smart^3");
            fields.add("resource_qttmxx.smart^1");
            fields.add("resource_ztbxcfjbs.smart^1");
            fields.add("resource_ztbxcfjtm.smart^1");
            fields.add("resource_ztbxctm.smart^1");
            fields.add("resource_isbn.smart^1");
            fields.add("resource_issn.smart^1");
            fields.add("resource_zrz.smart^1");
            fields.add("resource_cbz.smart^1");
            multiMatch.put("fields", fields);
            multiMatch.put("type", "best_fields");
            multiMatch.put("operator", "or");
            multiMatch.put("minimum_should_match", "2<75%");
            should4.put("multi_match", multiMatch);
            should.add(should4);

            bool.put("should", should);
            bool.put("minimum_should_match", 1);
            query.put("bool", bool);
            queryObject.put("query", query);

            // sort
            JSONArray sort = new JSONArray();
            JSONObject sort1 = new JSONObject();
            sort1.put("_score", "desc");
            sort.add(sort1);
            queryObject.put("sort", sort);

            // highlight
            JSONObject highlight = new JSONObject();
            highlight.put("require_field_match", false);
            JSONObject hlFields = new JSONObject();
            hlFields.put("resource_ztm.smart", new JSONObject());
            hlFields.put("resource_qttmxx.smart", new JSONObject());
            hlFields.put("resource_ztbxcfjbs.smart", new JSONObject());
            hlFields.put("resource_ztbxctm.smart", new JSONObject());
            hlFields.put("resource_blztm.smart", new JSONObject());
            highlight.put("fields", hlFields);
            queryObject.put("highlight", highlight);

            // aggs
            JSONObject aggs = new JSONObject();
            
            JSONObject byAuthor = new JSONObject();
            JSONObject authorTerms = new JSONObject();
            authorTerms.put("field", "resource_zrz_arr.keyword");
            authorTerms.put("size", 20);
            JSONArray authorExclude = new JSONArray();
            authorExclude.add("_missing_");
            authorTerms.put("exclude", authorExclude);
            byAuthor.put("terms", authorTerms);
            aggs.put("by_author", byAuthor);

            JSONObject byPublish = new JSONObject();
            JSONObject publishTerms = new JSONObject();
            publishTerms.put("field", "resource_cbz.keyword");
            publishTerms.put("size", 20);
            JSONArray publishExclude = new JSONArray();
            publishExclude.add("_missing_");
            publishTerms.put("exclude", publishExclude);
            byPublish.put("terms", publishTerms);
            aggs.put("by_publish", byPublish);

            queryObject.put("aggs", aggs);

            // 执行查询
            log.info("执行ES查询: {}", queryObject.toJSONString());
            JSONObject searchResult = esTemplate.search("data_dwd_dim_book_ztbxc_alsp_test", null, queryObject);
            
            List<JSONObject> records = new ArrayList<>();
            long total = 0;
            
            if (searchResult != null && searchResult.containsKey("hits")) {
                JSONObject hitsObj = searchResult.getJSONObject("hits");
                if (hitsObj.containsKey("total")) {
                    Object totalObj = hitsObj.get("total");
                    if (totalObj instanceof JSONObject) {
                        total = ((JSONObject) totalObj).getLongValue("value");
                    } else if (totalObj instanceof Number) {
                        total = ((Number) totalObj).longValue();
                    } else if (totalObj instanceof java.util.Map) {
                        Object val = ((java.util.Map<?,?>) totalObj).get("value");
                        if (val != null) {
                            total = Long.parseLong(val.toString());
                        }
                    } else if (totalObj instanceof String) {
                        try {
                            total = Long.parseLong((String) totalObj);
                        } catch (Exception e) {}
                    }
                }
                
                if (hitsObj.containsKey("hits")) {
                    JSONArray hitsArray = hitsObj.getJSONArray("hits");
                    for (int i = 0; i < hitsArray.size(); i++) {
                        JSONObject hit = hitsArray.getJSONObject(i);
                        if (hit.containsKey("_source")) {
                            JSONObject source = hit.getJSONObject("_source");
                            // 也可以把高亮内容一起放进去
                            if (hit.containsKey("highlight")) {
                                source.put("highlight", hit.getJSONObject("highlight"));
                            }
                            
                            // 在后端根据规则拼接 computed_title 字段，简化前端逻辑并防止由于高亮导致的覆盖问题
                            StringBuilder computedTitle = new StringBuilder();
                            String ztm = source.getString("resource_ztm");
                            if (ztm != null) computedTitle.append(ztm);
                            
                            String qttmxx = source.getString("resource_qttmxx");
                            if (qttmxx != null && !qttmxx.trim().isEmpty()) {
                                computedTitle.append(" : ").append(qttmxx);
                            }
                            
                            String ztbxcfjbs = source.getString("resource_ztbxcfjbs");
                            if (ztbxcfjbs != null && !ztbxcfjbs.trim().isEmpty()) {
                                computedTitle.append(". ").append(ztbxcfjbs);
                            }
                            
                            String ztbxcfjtm = source.getString("resource_ztbxcfjtm");
                            if (ztbxcfjtm != null && !ztbxcfjtm.trim().isEmpty()) {
                                computedTitle.append(", ").append(ztbxcfjtm);
                            }
                            
                            String blztm = source.getString("resource_blztm");
                            String blqttmxx = source.getString("resource_blqttmxx");
                            
                            StringBuilder parallelTitle = new StringBuilder();
                            if (blztm != null) parallelTitle.append(blztm);
                            if (blqttmxx != null && !blqttmxx.trim().isEmpty()) {
                                if (parallelTitle.length() > 0) parallelTitle.append(" : ");
                                parallelTitle.append(blqttmxx);
                            }
                            
                            if (parallelTitle.length() > 0) {
                                computedTitle.append("\n").append(parallelTitle);
                            }
                            
                            source.put("computed_title", computedTitle.toString());
                            
                            records.add(source);
                        }
                    }
                }
            }
            
            // 构造分页对象并设置给 Result
            // 不再使用 Mybatis-Plus 的 Page 对象，避免由于泛型擦除或 JSON 序列化引发的总数（total）被覆盖为当前页数据条数的问题
            JSONObject pageData = new JSONObject();
            pageData.put("records", records);
            pageData.put("total", total);
            pageData.put("size", pageSize);
            pageData.put("current", pageNo);
            
            // 计算总页数
            long pages = (total + pageSize - 1) / pageSize;
            pageData.put("pages", pages);

            result.setResult(pageData);
            result.setSuccess(true);
            log.info("API 返回的分页数据: total={}, records={}, current={}, size={}", total, records.size(), pageNo, pageSize);
        } catch (Exception e) {
            log.error("查询ES失败", e);
            result.setSuccess(false);
            result.setMessage("查询失败: " + e.getMessage());
        }
        return result;
    }
}
