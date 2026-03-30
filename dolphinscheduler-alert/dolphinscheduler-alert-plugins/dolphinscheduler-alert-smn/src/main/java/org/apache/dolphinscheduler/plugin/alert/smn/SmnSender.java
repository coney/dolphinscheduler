/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.apache.dolphinscheduler.plugin.alert.smn;

import org.apache.dolphinscheduler.alert.api.AlertResult;
import org.apache.dolphinscheduler.common.utils.JSONUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import lombok.extern.slf4j.Slf4j;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

@Slf4j
public final class SmnSender {

    private final String smnEndpoint;
    private final String projectId;
    private final String topicUrn;
    private final String xAuthToken;
    private final String subject;
    private final String messageContent;

    public SmnSender(Map<String, String> params) {
        smnEndpoint = params.get(SmnAlertConstants.NAME_SMN_ENDPOINT);
        projectId = params.get(SmnAlertConstants.NAME_PROJECT_ID);
        topicUrn = params.get(SmnAlertConstants.NAME_TOPIC_URN);
        xAuthToken = params.get(SmnAlertConstants.NAME_X_AUTH_TOKEN);
        subject = params.get(SmnAlertConstants.NAME_SUBJECT);
        messageContent = params.get(SmnAlertConstants.NAME_MESSAGE_CONTENT);
    }

    public AlertResult send(String title, String content) {
        AlertResult alertResult = new AlertResult();

        try {
            String url = buildUrl();
            Map<String, Object> requestBody = buildRequestBody(title, content);
            String jsonBody = JSONUtils.toJsonString(requestBody);

            log.info("Sending SMN alert, url: {}, requestBody: {}", url, jsonBody);

            // Create OkHttpClient with timeout
            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(SmnAlertConstants.DEFAULT_TIMEOUT, TimeUnit.MILLISECONDS)
                    .writeTimeout(SmnAlertConstants.DEFAULT_TIMEOUT, TimeUnit.MILLISECONDS)
                    .readTimeout(SmnAlertConstants.DEFAULT_TIMEOUT, TimeUnit.MILLISECONDS)
                    .build();

            // Build request
            Request request = new Request.Builder()
                    .url(url)
                    .header("X-Auth-Token", xAuthToken)
                    .header("Content-Type", "application/json")
                    .post(RequestBody.create(jsonBody, MediaType.parse("application/json")))
                    .build();

            // Execute request
            try (Response response = client.newCall(request).execute()) {
                int statusCode = response.code();
                String responseBody = response.body() != null ? response.body().string() : "";

                log.info("SMN alert response, statusCode: {}, body: {}", statusCode, responseBody);

                if (statusCode >= 200 && statusCode < 300) {
                    // Check if response contains message_id
                    if (responseBody.contains("message_id")) {
                        alertResult.setSuccess(true);
                        alertResult.setMessage("Send SMN alert success, response: " + responseBody);
                    } else {
                        alertResult.setSuccess(false);
                        alertResult.setMessage(
                                "Send SMN alert failed, response does not contain message_id: " + responseBody);
                    }
                } else {
                    log.error("Send SMN alert failed, statusCode: {}, body: {}", statusCode, responseBody);
                    alertResult.setSuccess(false);
                    alertResult
                            .setMessage("Send SMN alert failed, statusCode: " + statusCode + ", body: " + responseBody);
                }
            }
        } catch (Exception e) {
            log.error("Send SMN alert error", e);
            alertResult.setSuccess(false);
            alertResult.setMessage("Send SMN alert error: " + e.getMessage());
        }

        return alertResult;
    }

    private String buildUrl() {
        // URL format: {smnEndpoint}/v2/{project_id}/notifications/topics/{topic_urn}/publish
        return smnEndpoint + "/v2/" + projectId + "/notifications/topics/" + topicUrn + "/publish";
    }

    private Map<String, Object> buildRequestBody(String title, String content) {
        Map<String, Object> requestBody = new HashMap<>();

        // Use configured subject if available, otherwise use title
        String finalSubject = (subject != null && !subject.isEmpty()) ? subject : title;
        requestBody.put("subject", finalSubject);

        // Use configured messageContent if available, otherwise use content
        String finalMessage = (messageContent != null && !messageContent.isEmpty()) ? messageContent : content;
        requestBody.put("message", finalMessage);

        return requestBody;
    }
}
