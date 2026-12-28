package com.example.bank.web;

import com.example.bank.domain.Account;
import com.example.bank.domain.Transaction;
import com.example.bank.service.BankService;
import com.example.bank.web.dto.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final BankService service;

    public TransactionController(BankService service) {
        this.service = service;
    }

    @PostMapping("/deposit")
    public TransactionResult deposit(@Valid @RequestBody DepositRequest req) {
        service.deposit(req.accountNumber(), BigDecimal.valueOf(req.amount()));
        return result(req.accountNumber());
    }

    @PostMapping("/withdraw")
    public TransactionResult withdraw(@Valid @RequestBody WithdrawRequest req) {
        service.withdraw(req.accountNumber(), BigDecimal.valueOf(req.amount()));
        return result(req.accountNumber());
    }

    @PostMapping("/transfer")
    public TransferResult transfer(@Valid @RequestBody TransferRequest req) {
        service.transfer(req.fromAccount(), req.toAccount(), BigDecimal.valueOf(req.amount()));
        Account from = service.getAccount(req.fromAccount());
        Account to   = service.getAccount(req.toAccount());
        return new TransferResult(
                AccountDto.from(from),
                AccountDto.from(to),
                last(from),
                last(to));
    }

    private TransactionResult result(String number) {
        Account a = service.getAccount(number);
        return new TransactionResult(AccountDto.from(a), last(a));
    }

    private TransactionDto last(Account a) {
        List<Transaction> txs = a.getHistory();
        return TransactionDto.from(txs.get(txs.size() - 1), txs.size());
    }
}
