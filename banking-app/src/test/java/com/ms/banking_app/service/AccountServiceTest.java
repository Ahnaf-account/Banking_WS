package com.ms.banking_app.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ms.banking_app.dto.AccountDto;
import com.ms.banking_app.entity.Account;
import com.ms.banking_app.exception.AccountException;
import com.ms.banking_app.repository.AccountRepository;
import com.ms.banking_app.service.impl.AccountServiceImpl;

@ExtendWith(MockitoExtension.class)
public class AccountServiceTest {

	@InjectMocks
	private AccountServiceImpl accountService;

	@Mock
	private AccountRepository accountRepository;

	@BeforeEach
	public void setUp() {
		MockitoAnnotations.openMocks(this);		
	}

	@Test
	public void testCreateAccount() {
		Account account = new Account(1L ,"Banu", 10000);

		AccountDto accountDto = new AccountDto(1L ,"Banu", 10000);

		when(accountRepository.save(any(Account.class))).thenReturn(account);

		AccountDto result = accountService.createAccount(accountDto);

		assertNotNull(result);		
		assertEquals("Banu", result.getAccountHolderName());
		assertEquals(10000, result.getBalance());

		verify(accountRepository, times(1)).save(any(Account.class));

	}

	@Test
	void testGetAccountById() {

		Account account = new Account(
				1L,
				"Banu",
				10000
				);

		when(accountRepository.findById(account.getId()))
		.thenReturn(Optional.of(account));

		AccountDto result = accountService.getAccountById(account.getId());

		assertNotNull(result);
		assertEquals(1L, result.getId());
		assertEquals("Banu", result.getAccountHolderName());
		assertEquals(10000, result.getBalance());

		verify(accountRepository, times(1)).findById(account.getId());
	}

	@Test
	public void testDeposit() {
		Account account = new Account(1L, "Banu", 10000);

		when(accountRepository.findById(account.getId())).thenReturn(Optional.of(account));
		when(accountRepository.save(any(Account.class)))
		.thenAnswer(invocation -> invocation.getArgument(0));

		AccountDto result = accountService.deposit(1L, 10000);

		assertNotNull(result);
		assertEquals(1L, result.getId());
		assertEquals(20000, result.getBalance());

		verify(accountRepository, times(1)).findById(1L);
		verify(accountRepository, times(1)).save(any(Account.class));

	}

	@Test
	public void testWithdraw() {

		Account account = new Account(1L, "Banu", 10000);

		when(accountRepository.findById(1L))
		.thenReturn(Optional.of(account));

		when(accountRepository.save(any(Account.class)))
		.thenAnswer(invocation -> invocation.getArgument(0));

		AccountDto result = accountService.withdraw(1L, 4000);

		assertNotNull(result);
		assertEquals(1L, result.getId());
		assertEquals("Banu", result.getAccountHolderName());
		assertEquals(6000, result.getBalance());

		// Verify
		verify(accountRepository, times(1)).findById(1L);
		verify(accountRepository, times(1)).save(any(Account.class));
	}

	@Test
	public void testGetAllAccounts() {

		List<Account> accounts = Arrays.asList(
				new Account(1L, "Banu", 10000),
				new Account(2L, "Rahul", 20000),
				new Account(3L, "Arun", 30000)
				);

		when(accountRepository.findAll()).thenReturn(accounts);

		List<AccountDto> result = accountService.getAllAccounts();

		assertNotNull(result);
		assertEquals(3, result.size());

		assertEquals("Banu", result.get(0).getAccountHolderName());
		assertEquals(10000, result.get(0).getBalance());

		assertEquals("Rahul", result.get(1).getAccountHolderName());
		assertEquals(20000, result.get(1).getBalance());

		assertEquals("Arun", result.get(2).getAccountHolderName());
		assertEquals(30000, result.get(2).getBalance());

		verify(accountRepository, times(1)).findAll();
	}

	@Test
	public void testDeleteAccount() {

		Account account = new Account(1L, "Banu", 10000);

		when(accountRepository.findById(1L))
		.thenReturn(Optional.of(account));

		assertDoesNotThrow(() -> accountService.deleteAccount(1L));

		// Assert
		verify(accountRepository, times(1)).findById(1L);

		verify(accountRepository, times(1)).deleteById(1L);
	}

	@Test
	void testGetAccountByIdNotFound() {

		Long accountId = 100L;

		when(accountRepository.findById(accountId))
		.thenReturn(Optional.empty());

		AccountException exception = assertThrows(
				AccountException.class,
				() -> accountService.getAccountById(accountId)
				);

		assertEquals("Account not found", exception.getMessage());

		verify(accountRepository, times(1)).findById(accountId);
	}

}
