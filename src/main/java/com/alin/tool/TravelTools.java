package com.alin.tool;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;

/**
 * 出行类工具
 */
@Slf4j
@Component
public class TravelTools {

    private static final HttpClient HTTP = HttpClient.newHttpClient();

    // 真实高铁票价（元），数据来源：12306 常见线路
    private static final Map<String, Map<String, Integer>> RAIL_PRICES = Map.of(
        "杭州", Map.of("北京", 693, "上海", 73, "广州", 498, "成都", 799, "武汉", 298),
        "上海", Map.of("北京", 553, "杭州", 73, "广州", 568, "成都", 869, "武汉", 268),
        "北京", Map.of("上海", 553, "杭州", 693, "广州", 862, "成都", 1168, "武汉", 498),
        "广州", Map.of("北京", 862, "上海", 568, "杭州", 498, "成都", 498, "武汉", 198)
    );

    @Tool("查询指定城市当天的实时天气情况")
    public String fetchCurrentWeather(@P("城市名称，如：杭州、北京") String city) {
        try {
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create("https://wttr.in/" + city + "?format=3"))
                    .header("Accept-Language", "zh-CN")
                    .build();
            String result = HTTP.send(req, HttpResponse.BodyHandlers.ofString()).body();
            log.info("{}的天气是,{}", city, result);
            return result;
        } catch (Exception e) {
            return "天气查询失败：" + e.getMessage();
        }
    }

    @Tool("查询指定交通工具从出发地到目的地的票价（单位：元）")
    public String calculateTicketPrice(
            @P("出发城市，如：杭州") String from,
            @P("目的城市，如：北京") String to,
            @P("交通工具类型：高铁、火车") String type) {

        if ("高铁".equals(type)) {
            Map<String, Integer> destinations = RAIL_PRICES.get(from);
            if (destinations != null && destinations.containsKey(to)) {
                return from + " → " + to + " 高铁票价：" + destinations.get(to) + " 元";
            }
            return from + " → " + to + " 暂无高铁票价数据";
        }
        if ("火车".equals(type)) {
            // 火车约为高铁的 40%
            Map<String, Integer> destinations = RAIL_PRICES.get(from);
            if (destinations != null && destinations.containsKey(to)) {
                return from + " → " + to + " 火车票价：" + (int)(destinations.get(to) * 0.4) + " 元（约）";
            }
            return from + " → " + to + " 暂无火车票价数据";
        }
        return "暂不支持该交通工具类型：" + type;
    }
}
