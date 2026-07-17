package com.alin.runner;

import com.alin.agent.CriticAgent;
import com.alin.agent.MainRouteAgent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Scanner;
import java.util.concurrent.CountDownLatch;

@Slf4j
@Component
@RequiredArgsConstructor
public class AgentRunner implements CommandLineRunner {

    private static final String USER_ID = "alin";

    private final MainRouteAgent routeAgent;
    private final CriticAgent criticAgent;

    @Override
    public void run(String... args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        log.info("--- Agent 启动 ---");

        while (true) {
            String query = scanner.nextLine();
            log.info("用户提问: {}", query);

            int maxRetry = 3;
            for (int i = 0; i < maxRetry; i++) {
                CountDownLatch latch = new CountDownLatch(1);
                StringBuilder sb = new StringBuilder();

                routeAgent.call(USER_ID, query)
                        .onPartialResponse(token -> {
                            System.out.print(token);
                            sb.append(token);
                        })
                        .onToolExecuted(t -> log.info("[工具] {} | 入参: {} | 结果: {}",
                                t.request().name(), t.request().arguments(), t.result()))
                        .onCompleteResponse(r -> {
                            System.out.println();
                            latch.countDown();
                        })
                        .onError(e -> {
                            log.error("出错: {}", e.getMessage());
                            latch.countDown();
                        })
                        .start();

                latch.await();
                String result = sb.toString();

                if (result.startsWith("[NEED_INFO]")) {
                    break;
                }

                String verdict = criticAgent.call("用户的问题:" + query + "\nAgent的解决方案:" + result);
                if (verdict.startsWith("PASS")) {
                    break;
                }
                if (verdict.startsWith("ABORT")) {
                    log.info("[Critic] 需求无法满足，终止重试");
                    System.out.println(verdict.substring("ABORT: ".length()));
                    break;
                }
                log.info("[Critic] 第{}次重试，原因：{}", i + 1, verdict);
                query = query + "\n（上次回答不足，请重新执行。评审意见：" + verdict + "）";
            }
        }
    }
}
