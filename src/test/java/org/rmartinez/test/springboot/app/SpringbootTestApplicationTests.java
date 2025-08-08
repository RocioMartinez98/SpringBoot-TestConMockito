package org.rmartinez.test.springboot.app;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.rmartinez.test.springboot.app.exceptions.DineroInsuficienteException;
import org.rmartinez.test.springboot.app.models.Cuenta;
import org.rmartinez.test.springboot.app.repositories.BancoRepository;
import org.rmartinez.test.springboot.app.repositories.CuentaRepository;
import org.rmartinez.test.springboot.app.services.CuentaService;
import org.rmartinez.test.springboot.app.models.*;

import org.rmartinez.test.springboot.app.services.CuentaServiceImpl;
import org.springframework.boot.test.context.SpringBootTest;
import org.junit.*;

import java.math.BigDecimal;

@SpringBootTest
class SpringbootTestApplicationTests {
	@Mock
	CuentaRepository cuentaRepository;
	@Mock
	BancoRepository bancoRepository;
	@InjectMocks
	CuentaServiceImpl service;

	@BeforeEach
	void setUp() {
		/*cuentaRepository = mock(CuentaRepository.class);
		bancoRepository = mock(BancoRepository.class);
		service = new CuentaServiceImpl(cuentaRepository, bancoRepository);

        Datos.CUENTA_001.setSaldo(new BigDecimal("1000"));
		Datos.CUENTA_002.setSaldo(new BigDecimal("2000"));
		Datos.BANCO.setTotalTransferencias(0);*/
	}

	@Test
	void contextLoads() {
		when(cuentaRepository.findById(1L)).thenReturn(Datos.crearCuenta001());
		when(cuentaRepository.findById(2L)).thenReturn(Datos.crearCuenta002());
		when(bancoRepository.findById(1L)).thenReturn(Datos.crearBanco());

		BigDecimal saldoOrigen = service.revisarSaldo(1L);
		BigDecimal saldoDestino = service.revisarSaldo(2L);

		Assertions.assertEquals("1000", saldoOrigen.toPlainString());
		Assertions.assertEquals("2000", saldoDestino.toPlainString());

		service.transferir(1L, 2L , new BigDecimal("100"), 1L);
		saldoOrigen = service.revisarSaldo(1L);
		saldoDestino = service.revisarSaldo(2L);
		Assertions.assertEquals("900", saldoOrigen.toPlainString());
		Assertions.assertEquals("2100", saldoDestino.toPlainString());

		int total = service.revisarTotalTransferencias(1L);
		Assertions.assertEquals(1, total);
		verify(cuentaRepository,times(3)).findById(1L);
		verify(cuentaRepository, times(3)).findById(2L);
		verify(cuentaRepository, times(2)).update(any(Cuenta.class));

		verify(bancoRepository, times(2)).findById(1L);
		verify(bancoRepository).update(any(Banco.class));

		verify(cuentaRepository, times(6)).findById(anyLong());
		verify(cuentaRepository, never()).findAll();


	}

	@Test
	void contextLoads2() {
		when(cuentaRepository.findById(1L)).thenReturn(Datos.crearCuenta001());
		when(cuentaRepository.findById(2L)).thenReturn(Datos.crearCuenta002());
		when(bancoRepository.findById(1L)).thenReturn(Datos.crearBanco());

		BigDecimal saldoOrigen = service.revisarSaldo(1L);
		BigDecimal saldoDestino = service.revisarSaldo(2L);

		Assertions.assertEquals("1000", saldoOrigen.toPlainString());
		Assertions.assertEquals("2000", saldoDestino.toPlainString());

		Assertions.assertThrows(DineroInsuficienteException.class,() -> {
			service.transferir(1L, 2L , new BigDecimal("1200"), 1L);
		});

		saldoOrigen = service.revisarSaldo(1L);
		saldoDestino = service.revisarSaldo(2L);
		Assertions.assertEquals("1000", saldoOrigen.toPlainString());
		Assertions.assertEquals("2000", saldoDestino.toPlainString());

		int total = service.revisarTotalTransferencias(1L);
		Assertions.assertEquals(0, total);
		verify(cuentaRepository,times(3)).findById(1L);
		verify(cuentaRepository, times(2)).findById(2L);
		verify(cuentaRepository, never()).update(any(Cuenta.class));

		verify(bancoRepository, times(1)).findById(1L);
		verify(bancoRepository, never()).update(any(Banco.class));

		verify(cuentaRepository, times(5)).findById(anyLong());
		verify(cuentaRepository, never()).findAll();
	}

	@Test
	void contextLoads3() {
		when(cuentaRepository.findById(1L)).thenReturn(Datos.crearCuenta001());

		Cuenta cuenta1 = service.findById(1L);
		Cuenta cuenta2 = service.findById(1L);

		Assertions.assertSame(cuenta1, cuenta2);
		Assertions.assertTrue(cuenta1 == cuenta2);
		Assertions.assertEquals("Rocio", cuenta1.getPersona());
		Assertions.assertEquals("Rocio", cuenta2.getPersona());

		verify(cuentaRepository, times(2)).findById(1L);

	}
}
