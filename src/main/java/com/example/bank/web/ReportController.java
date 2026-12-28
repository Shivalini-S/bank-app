package com.example.bank.web;

import com.example.bank.domain.AccountType;
import com.example.bank.domain.Transaction;
import com.example.bank.service.BankService;
import com.example.bank.web.dto.AccountDto;
import com.example.bank.web.dto.TransactionDto;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final BankService service;

    public ReportController(BankService service) { this.service = service; }

    @GetMapping("/high-value")
    public List<AccountDto> highValue(@RequestParam(defaultValue = "0") double threshold) {
        return service.highValue(BigDecimal.valueOf(threshold)).stream()
                .map(AccountDto::from).toList();
    }

    @GetMapping("/totals-by-type")
    public Map<AccountType, BigDecimal> totalsByType() {
        return service.totals();
    }

    @GetMapping("/deposits-by-type")
    public Map<AccountType, BigDecimal> depositsByType() {
        return service.depositsByType();
    }

    @GetMapping("/top-transactions")
    public List<TransactionDto> topTransactions(@RequestParam(defaultValue = "5") int n) {
        List<Transaction> txs = service.topTransactions(n);
        return IntStream.range(0, txs.size())
                .mapToObj(i -> TransactionDto.from(txs.get(i), i))
                .toList();
    }

    @GetMapping("/top-customers")
    public List<String> topCustomers(@RequestParam(defaultValue = "5") int n) {
        return service.topCustomers(n);
    }
}
