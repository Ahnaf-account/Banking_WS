package com.ms.banking_app.mapper;

import com.ms.banking_app.dto.AccountDto;
import com.ms.banking_app.entity.Account;

public class AccountMapper {
	
	// convert dto to entity
	public static Account mapToAccount(AccountDto accountDto) {
		Account account = new Account(
				accountDto.getId(),
				accountDto.getAccountHolderName(),
				accountDto.getBalance()
				);
		return account;		
	}
	
	//convert entity to dto
	public static AccountDto mapToAccountDto(Account account) {
		AccountDto accountDto = new AccountDto(
				account.getId(),
				account.getAccountHolderName(),
				account.getBalance()
				);
		return accountDto;		
	}

}
