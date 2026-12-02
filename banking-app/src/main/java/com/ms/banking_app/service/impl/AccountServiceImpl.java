package com.ms.banking_app.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.ms.banking_app.dto.AccountDto;
import com.ms.banking_app.entity.Account;
import com.ms.banking_app.exception.AccountException;
import com.ms.banking_app.mapper.AccountMapper;
import com.ms.banking_app.repository.AccountRepository;
import com.ms.banking_app.service.AccountService;

@Service
public class AccountServiceImpl implements AccountService{
	
	private AccountRepository accountRepository;

	public AccountServiceImpl(AccountRepository accountRepository) {
		super();
		this.accountRepository = accountRepository;
	}
	
	@Override
	public AccountDto createAccount(AccountDto accountDto) {
		Account account = AccountMapper.mapToAccount(accountDto);
		Account savedAccount =accountRepository.save(account);
		return AccountMapper.mapToAccountDto(savedAccount);
	}
	
	@Override
	public AccountDto getAccountById(Long id) {
		Account account = accountRepository.findById(id)
				.orElseThrow(() -> new AccountException("Account not found"));
		return AccountMapper.mapToAccountDto(account);
	}

	@Override
	public AccountDto deposit(Long id, double amount) {
		Account account = accountRepository.findById(id)
				.orElseThrow( () -> new AccountException("Account not found"));
		if (amount <= 0) {
		    throw new AccountException("Deposit amount must be greater than zero");
		}
		double total = account.getBalance() + amount;
		account.setBalance(total);
		Account savedAccount = accountRepository.save(account);
		return AccountMapper.mapToAccountDto(savedAccount);
	}

	@Override
	public AccountDto withdraw(Long id, double amount) {
		Account account = accountRepository.findById(id)
				.orElseThrow( () -> new AccountException("Account not found"));
		if(account.getBalance() < amount) {
			throw new AccountException("InSufficient Balance");
		}
		double total = account.getBalance() - amount;
		account.setBalance(total);
		Account savedAccount = accountRepository.save(account);		
		return AccountMapper.mapToAccountDto(savedAccount);
	}

	@Override
	public List<AccountDto> getAllAccounts() {
		List<Account> account = accountRepository.findAll();
		return account.stream().map((accounts) -> AccountMapper.mapToAccountDto(accounts))
			.collect(Collectors.toList());
	}

	@Override
	public void deleteAccount(Long id) {
		accountRepository.findById(id)
				.orElseThrow(() -> new AccountException("Account not found"));
		accountRepository.deleteById(id);
	}
	
	

}
