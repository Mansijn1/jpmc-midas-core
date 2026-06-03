package com.jpmc.midascore.component;

import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.foundation.Balance;
import com.jpmc.midascore.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BalanceController {

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/balance")
    public Balance getBalance(@RequestParam long userId) { // Humne yahan primitive long kar diya!

        // Ab yeh JPMC ki original UserRepository se 100% match karega bina kisi error ke!
        UserRecord user = userRepository.findById(userId);

        if (user != null) {
            return new Balance(user.getBalance());
        } else {
            return new Balance(0f);
        }
    }
}