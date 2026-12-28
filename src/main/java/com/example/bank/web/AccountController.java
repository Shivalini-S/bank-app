package com.example.bank.web;

import com.example.bank.domain.Account;
import com.example.bank.domain.AccountType;
import com.example.bank.domain.Customer;
import com.example.bank.service.BankService;
import com.example.bank.web.dto.AccountDto;
import com.example.bank.web.dto.OpenAccountRequest;
import com.example.bank.web.dto.TransactionDto;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.IntStream;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final BankService service;

    public AccountController(BankService service) {
        this.service = service;
    }

    @GetMapping
    public List<AccountDto> list() {
        return service.all().stream().map(AccountDto::from).toList();
    }

    @GetMapping("/{number}")
    public AccountDto get(@PathVariable String number) {
        return AccountDto.from(service.getAccount(number));
    }

    @GetMapping("/{number}/transactions")
    public List<TransactionDto> transactions(@PathVariable String number) {
        var txs = service.getAccount(number).getHistory();
        return IntStream.range(0, txs.size())
                .mapToObj(i -> TransactionDto.from(txs.get(i), i))
                .toList();
    }

    @PostMapping
    public ResponseEntity<AccountDto> open(@Valid @RequestBody OpenAccountRequest req) {
        Customer c = new Customer(
                req.customer().id(), req.customer().name(), req.customer().email());
        AccountType type = AccountType.valueOf(req.accountType().toUpperCase());
        double od = req.overdraftLimit() == null ? 0 : req.overdraftLimit();
        Account a = service.open(type, c,
                BigDecimal.valueOf(req.initialDeposit()), BigDecimal.valueOf(od));
        return ResponseEntity.status(HttpStatus.CREATED).body(AccountDto.from(a));
    }

    @PostMapping("/{number}/interest")
    public AccountDto applyInterest(@PathVariable String number) {
        service.applyInterest(number);
        return AccountDto.from(service.getAccount(number));
    }
}
