package com.pinai.util;


import com.alibaba.fastjson.JSONObject;
import org.springframework.http.*;
import org.springframework.web.client.RequestCallback;
import org.springframework.web.client.ResponseExtractor;
import org.springframework.web.client.RestTemplate;

import java.util.Iterator;
import java.util.Map;
import java.util.Objects;

/**
 * [Http请求]
 *
 * @author ljzhong
 * @date 2022/12/20/16:24
 */
public class HttpUtil {
    /**
     * 通用post请求封装
     *
     * @param url
     * @param jsonData
     * @return
     */
    public static String httpPost(String url, JSONObject jsonData) {
        RestTemplate restTemplate = new RestTemplate();
        //设置Http Header
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json");
        headers.add("Accept", "application/json, text/plain, */*");
        //设置请求媒体数据类型
        headers.setContentType(MediaType.APPLICATION_JSON);
        //设置返回媒体数据类型
        headers.add("Accept", MediaType.APPLICATION_JSON.toString());
        HttpEntity<String> formEntity = new HttpEntity<String>(jsonData.toString(), headers);
        return restTemplate.postForObject(url, formEntity, String.class);
    }

    /**
     * 通用get请求
     *
     * @param url
     * @return
     */
    public String httpGet(String url) {
        RestTemplate restTemplate = new RestTemplate();
        //设置Http Header
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json");
        headers.add("Accept", "application/json, text/plain, */*");
        //设置请求媒体数据类型
        headers.setContentType(MediaType.APPLICATION_JSON);
        //设置返回媒体数据类型
        headers.add("Accept", MediaType.APPLICATION_JSON.toString());
        return restTemplate.getForObject(url, String.class);
    }

    /**
     * 自定义请求头的post请求
     *
     * @param url
     * @param jsonData
     * @param jsonHeaders
     * @return
     */

    public String httpPost(String url, JSONObject jsonData, JSONObject jsonHeaders) {
        RestTemplate restTemplate = new RestTemplate();
        //设置Http Header
        HttpHeaders headers = getHeaders(jsonHeaders);
        //设置请求媒体数据类型
        headers.setContentType(MediaType.APPLICATION_JSON);
        //设置返回媒体数据类型
        headers.add("Accept", MediaType.APPLICATION_JSON.toString());
        HttpEntity<String> formEntity = new HttpEntity<String>(jsonData.toString(), headers);
        return restTemplate.postForObject(url, formEntity, String.class);
    }


    /**
     * 自定义请求头的get请求
     *
     * @param url
     * @param jsonHeaders
     * @return
     */
    public String httpGet(String url, JSONObject jsonHeaders) {
        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = getHeaders(jsonHeaders);
        HttpEntity request = new HttpEntity(headers);
        // 构造execute()执行所需要的参数。
        RequestCallback requestCallback = restTemplate.httpEntityCallback(request, JSONObject.class);
        ResponseExtractor<ResponseEntity<JSONObject>> responseExtractor = restTemplate.responseEntityExtractor(JSONObject.class);
        // 执行execute()，发送请求
        return Objects.requireNonNull(Objects.requireNonNull(restTemplate.execute(url, HttpMethod.GET, requestCallback, responseExtractor)).getBody()).toString();
    }


    /**
     * json转化请求头
     *
     * @param jsonHeaders
     * @return
     */
    public static HttpHeaders getHeaders(JSONObject jsonHeaders) {
        Iterator iterator = jsonHeaders.entrySet().iterator();
        HttpHeaders headers = new HttpHeaders();
        while (iterator.hasNext()) {
            Map.Entry entry = (Map.Entry) iterator.next();
            headers.add(entry.getKey().toString(), entry.getValue().toString());
        }
        return headers;
    }

    public static void main(String[] args) {
        String pwd = "6515551", phone = "651561";
        JSONObject jsonObject = new JSONObject();
        JSONObject jsonData = jsonObject.fluentPut("endArea", "1234").fluentPut("endQrCode", "1234").
                fluentPut("hollerType", "1").
                fluentPut("jobStatus", "1").
                fluentPut("jobWeight", "1").
                fluentPut("startArea", "1234").
                fluentPut("startQrCode", "1234").
                fluentPut("touchOffStation", "1234");
        String data = httpPost("http://192.168.200.12:6080/job/add", jsonData);
        System.out.println("post请求成功");
        System.err.println(data);
    }
}
