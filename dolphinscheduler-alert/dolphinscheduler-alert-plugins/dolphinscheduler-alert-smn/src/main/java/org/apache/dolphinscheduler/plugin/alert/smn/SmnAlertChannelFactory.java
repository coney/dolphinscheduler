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

import org.apache.dolphinscheduler.alert.api.AlertChannel;
import org.apache.dolphinscheduler.alert.api.AlertChannelFactory;
import org.apache.dolphinscheduler.spi.params.base.PluginParams;
import org.apache.dolphinscheduler.spi.params.base.Validate;
import org.apache.dolphinscheduler.spi.params.input.InputParam;

import java.util.Arrays;
import java.util.List;

import com.google.auto.service.AutoService;

@AutoService(AlertChannelFactory.class)
public final class SmnAlertChannelFactory implements AlertChannelFactory {

    @Override
    public String name() {
        return "SMN";
    }

    @Override
    public List<PluginParams> params() {

        InputParam smnEndpoint = InputParam.newBuilder(
                SmnAlertConstants.NAME_SMN_ENDPOINT,
                SmnAlertConstants.SMN_ENDPOINT)
                .setPlaceholder("https://smn.cn-north-4.myhuaweicloud.com")
                .addValidate(Validate.newBuilder()
                        .setRequired(true)
                        .build())
                .build();

        InputParam projectId = InputParam.newBuilder(
                SmnAlertConstants.NAME_PROJECT_ID,
                SmnAlertConstants.PROJECT_ID)
                .setPlaceholder("your-project-id")
                .addValidate(Validate.newBuilder()
                        .setRequired(true)
                        .build())
                .build();

        InputParam topicUrn = InputParam.newBuilder(
                SmnAlertConstants.NAME_TOPIC_URN,
                SmnAlertConstants.TOPIC_URN)
                .setPlaceholder("urn:smn:cn-north-4:project-id:topic-name")
                .addValidate(Validate.newBuilder()
                        .setRequired(true)
                        .build())
                .build();

        // AK/SK authentication parameters (replacing X-Auth-Token)
        InputParam accessKey = InputParam.newBuilder(
                SmnAlertConstants.NAME_ACCESS_KEY,
                SmnAlertConstants.ACCESS_KEY)
                .setPlaceholder("your-access-key-id")
                .addValidate(Validate.newBuilder()
                        .setRequired(true)
                        .build())
                .build();

        InputParam secretKey = InputParam.newBuilder(
                SmnAlertConstants.NAME_SECRET_KEY,
                SmnAlertConstants.SECRET_KEY)
                .setPlaceholder("your-secret-access-key")
                .setType("password")
                .addValidate(Validate.newBuilder()
                        .setRequired(true)
                        .build())
                .build();

        InputParam subject = InputParam.newBuilder(
                SmnAlertConstants.NAME_SUBJECT,
                SmnAlertConstants.SUBJECT)
                .setPlaceholder("Alert from DolphinScheduler")
                .addValidate(Validate.newBuilder()
                        .setRequired(false)
                        .build())
                .build();

        InputParam messageContent = InputParam.newBuilder(
                SmnAlertConstants.NAME_MESSAGE_CONTENT,
                SmnAlertConstants.MESSAGE_CONTENT)
                .setPlaceholder("Leave empty to use alert content")
                .addValidate(Validate.newBuilder()
                        .setRequired(false)
                        .build())
                .build();

        return Arrays.asList(smnEndpoint, projectId, topicUrn, accessKey, secretKey, subject, messageContent);
    }

    @Override
    public AlertChannel create() {
        return new SmnAlertChannel();
    }
}
