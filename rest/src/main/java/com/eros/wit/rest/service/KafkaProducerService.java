package com.eros.wit.rest.service;

import com.eros.wit.rest.dto.CalculationRequest;
import com.eros.wit.rest.dto.CalculationResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.header.internals.RecordHeader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.requestreply.ReplyingKafkaTemplate;
import org.springframework.kafka.requestreply.RequestReplyFuture;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class KafkaProducerService {

    private static final String MDC_REQUEST_ID_KEY = "requestId";

    @Value("${kafka.topic.request}")
    private String requestTopic;

    @Value("${kafka.reply.timeout-seconds:10}")
    private long replyTimeoutSeconds;

    private final ReplyingKafkaTemplate<String, CalculationRequest, CalculationResponse> replyingKafkaTemplate;

    public KafkaProducerService(ReplyingKafkaTemplate<String, CalculationRequest, CalculationResponse> replyingKafkaTemplate) {
        this.replyingKafkaTemplate = replyingKafkaTemplate;
    }

    public CalculationResponse sendAndReceive(CalculationRequest request) throws Exception {
        String requestId = MDC.get(MDC_REQUEST_ID_KEY);

        log.info("Sending calculation request to Kafka | operation={} a={} b={} requestId={}",
                request.getOperation(), request.getA(), request.getB(), requestId);

        ProducerRecord<String, CalculationRequest> record = new ProducerRecord<>(requestTopic, request);

        if (requestId != null) {
            record.headers().add(new RecordHeader(MDC_REQUEST_ID_KEY,
                    requestId.getBytes(StandardCharsets.UTF_8)));
        }

        RequestReplyFuture<String, CalculationRequest, CalculationResponse> future =
                replyingKafkaTemplate.sendAndReceive(record);

        SendResult<String, CalculationRequest> sendResult = future.getSendFuture().get(replyTimeoutSeconds, TimeUnit.SECONDS);
        log.debug("Message sent to topic={} partition={} offset={}",
                sendResult.getRecordMetadata().topic(),
                sendResult.getRecordMetadata().partition(),
                sendResult.getRecordMetadata().offset());

        CalculationResponse response = future.get(replyTimeoutSeconds, TimeUnit.SECONDS).value();
        log.info("Received calculation result | result={} requestId={}", response.getResult(), requestId);

        return response;
    }
}
