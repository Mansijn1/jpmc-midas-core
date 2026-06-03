package com.jpmc.midascore.component;

import com.jpmc.midascore.foundation.Transaction;
import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.entity.TransactionRecord;
import com.jpmc.midascore.repository.UserRepository;
import com.jpmc.midascore.repository.TransactionRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class KafkaConsumer {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TransactionRecordRepository transactionRecordRepository;

    private final RestTemplate restTemplate = new RestTemplate();
    // Tumhare computer ke custom port 8082 ke hisab se URL set kiya hai
    private final String incentiveUrl = "http://localhost:8082/incentive";

    @KafkaListener(topics = "${general.kafka-topic}", groupId = "midas-group")
    public void listen(Transaction transaction) {
        UserRecord sender = userRepository.findById(transaction.getSenderId());
        UserRecord recipient = userRepository.findById(transaction.getRecipientId());

        if (sender != null && recipient != null) {
            if (sender.getBalance() >= transaction.getAmount()) {

                // 1. External Incentive Service se cashback fetch karna
                float incentiveAmount = 0.0f;
                try {
                    IncentiveResponse response = restTemplate.postForObject(incentiveUrl, transaction, IncentiveResponse.class);
                    if (response != null) {
                        incentiveAmount = response.getAmount();
                    }
                } catch (Exception e) {
                    // Fail होने पर safe state fallback
                }

                // 2. Balances Update Logic (Recipient ko incentive milega, sender se sirf amount minus hoga)
                sender.setBalance(sender.getBalance() - transaction.getAmount());
                recipient.setBalance(recipient.getBalance() + transaction.getAmount() + incentiveAmount);

                // 3. Database records save karna
                userRepository.save(sender);
                userRepository.save(recipient);

                TransactionRecord record = new TransactionRecord(sender, recipient, transaction.getAmount(), incentiveAmount);
                transactionRecordRepository.save(record);
            }
        }
    }

    // Helper class to map external JSON response {"amount": ...}
    private static class IncentiveResponse {
        private float amount;
        public float getAmount() { return amount; }
        public void setAmount(float amount) { this.amount = amount; }
    }
}