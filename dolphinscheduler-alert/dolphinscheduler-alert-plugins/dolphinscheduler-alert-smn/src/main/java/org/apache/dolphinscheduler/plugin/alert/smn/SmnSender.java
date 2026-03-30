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

import java.util.Map;

import lombok.extern.slf4j.Slf4j;

import com.huaweicloud.sdk.core.auth.BasicCredentials;
import com.huaweicloud.sdk.core.http.HttpConfig;
import com.huaweicloud.sdk.core.region.Region;
import com.huaweicloud.sdk.smn.v2.SmnClient;
import com.huaweicloud.sdk.smn.v2.model.PublishMessageRequest;
import com.huaweicloud.sdk.smn.v2.model.PublishMessageRequestBody;
import com.huaweicloud.sdk.smn.v2.model.PublishMessageResponse;

@Slf4j
public final class SmnSender {

    private final String smnEndpoint;
    private final String projectId;
    private final String topicUrn;
    private final String accessKey;
    private final String secretKey;
    private final String subject;
    private final String messageContent;

    public SmnSender(Map<String, String> params) {
        smnEndpoint = params.get(SmnAlertConstants.NAME_SMN_ENDPOINT);
        projectId = params.get(SmnAlertConstants.NAME_PROJECT_ID);
        topicUrn = params.get(SmnAlertConstants.NAME_TOPIC_URN);
        accessKey = params.get(SmnAlertConstants.NAME_ACCESS_KEY);
        secretKey = params.get(SmnAlertConstants.NAME_SECRET_KEY);
        subject = params.get(SmnAlertConstants.NAME_SUBJECT);
        messageContent = params.get(SmnAlertConstants.NAME_MESSAGE_CONTENT);
    }

    public AlertResult send(String title, String content) {
        AlertResult alertResult = new AlertResult();

        try {
            // Create SMN client with AK/SK authentication
            SmnClient client = createSmnClient();

            // Build the message request
            String finalSubject = (subject != null && !subject.isEmpty()) ? subject : title;
            String finalMessage = (messageContent != null && !messageContent.isEmpty()) ? messageContent : content;

            PublishMessageRequestBody requestBody = new PublishMessageRequestBody()
                    .withSubject(finalSubject)
                    .withMessage(finalMessage);

            PublishMessageRequest request = new PublishMessageRequest()
                    .withTopicUrn(topicUrn)
                    .withBody(requestBody);

            log.info("Sending SMN alert, topicUrn: {}, subject: {}, message: {}", topicUrn, finalSubject, finalMessage);

            // Send the message
            PublishMessageResponse response = client.publishMessage(request);

            log.info("SMN alert response, messageId: {}, requestId: {}",
                    response.getMessageId(), response.getRequestId());

            if (response.getMessageId() != null && !response.getMessageId().isEmpty()) {
                alertResult.setSuccess(true);
                alertResult.setMessage("Send SMN alert success, messageId: " + response.getMessageId());
            } else {
                alertResult.setSuccess(false);
                alertResult.setMessage("Send SMN alert failed, no messageId returned");
            }

        } catch (Exception e) {
            log.error("Send SMN alert error", e);
            alertResult.setSuccess(false);
            alertResult.setMessage("Send SMN alert error: " + e.getMessage());
        }

        return alertResult;
    }

    private SmnClient createSmnClient() {
        // Create credentials with AK/SK
        BasicCredentials auth = new BasicCredentials()
                .withAk(accessKey)
                .withSk(secretKey)
                .withProjectId(projectId);

        // Configure HTTP settings
        HttpConfig httpConfig = HttpConfig.getDefaultHttpConfig();

        // Extract region from endpoint (e.g., cn-north-4 from https://smn.cn-north-4.myhuaweicloud.com)
        String regionName = extractRegionFromEndpoint(smnEndpoint);
        Region region = new Region(regionName, smnEndpoint);

        // Create SMN client
        return SmnClient.newBuilder()
                .withCredential(auth)
                .withRegion(region)
                .withHttpConfig(httpConfig)
                .build();
    }

    private String extractRegionFromEndpoint(String endpoint) {
        // Extract region from endpoint URL
        // Example: https://smn.cn-north-4.myhuaweicloud.com -> cn-north-4
        try {
            String[] parts = endpoint.split("\\.");
            if (parts.length >= 2) {
                // parts[0] = "https://smn"
                // parts[1] = "cn-north-4"
                return parts[1];
            }
        } catch (Exception e) {
            log.warn("Failed to extract region from endpoint: {}, using default", endpoint);
        }
        // Default region if extraction fails
        return "cn-north-4";
    }
}
