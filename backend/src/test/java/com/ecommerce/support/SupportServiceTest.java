package com.ecommerce.support;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ecommerce.TestData;
import com.ecommerce.common.exception.ConflictException;
import com.ecommerce.common.exception.NotFoundException;
import com.ecommerce.order.repository.OrderRepository;
import com.ecommerce.support.dto.CreateTicketRequest;
import com.ecommerce.support.entity.SupportTicket;
import com.ecommerce.support.entity.TicketCategory;
import com.ecommerce.support.entity.TicketStatus;
import com.ecommerce.support.repository.SupportTicketRepository;
import com.ecommerce.support.service.SupportService;
import com.ecommerce.user.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class SupportServiceTest {

	private final SupportTicket ticket = TestData.withId(
			new SupportTicket(TestData.customer(1), null, "Retard", TicketCategory.DELIVERY, "Où est mon colis ?"), 5);

	@Mock
	private SupportTicketRepository ticketRepository;
	@Mock
	private OrderRepository orderRepository;
	@Mock
	private UserRepository userRepository;
	@InjectMocks
	private SupportService supportService;

	@Test
	void ticketCannotReferenceAnotherCustomersOrder() {
		when(orderRepository.findByIdAndCustomerId(50L, 1L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> supportService.create(1L,
				new CreateTicketRequest("Retard", TicketCategory.DELIVERY, "Message", 50L)))
				.isInstanceOf(NotFoundException.class);
		verify(ticketRepository, never()).save(any());
	}

	@Test
	void repliesMoveTheTicketBetweenShopAndCustomer() {
		when(ticketRepository.findById(5L)).thenReturn(Optional.of(ticket));
		when(ticketRepository.findByIdAndCustomerId(5L, 1L)).thenReturn(Optional.of(ticket));
		when(userRepository.findById(2L)).thenReturn(Optional.of(TestData.admin(2)));

		var afterAdmin = supportService.replyAsAdmin(2L, 5L, "Il arrive demain.");
		assertThat(afterAdmin.status()).isEqualTo(TicketStatus.WAITING_FOR_CUSTOMER);
		assertThat(afterAdmin.replies().getFirst().fromSupport()).isTrue();

		var afterCustomer = supportService.replyAsCustomer(1L, 5L, "Merci");
		assertThat(afterCustomer.status()).isEqualTo(TicketStatus.IN_PROGRESS);
		assertThat(afterCustomer.replies()).hasSize(2);
	}

	@Test
	void closedTicketAcceptsNothing() {
		ticket.changeStatus(TicketStatus.CLOSED);
		when(ticketRepository.findById(5L)).thenReturn(Optional.of(ticket));
		when(ticketRepository.findByIdAndCustomerId(5L, 1L)).thenReturn(Optional.of(ticket));

		assertThatThrownBy(() -> supportService.replyAsCustomer(1L, 5L, "Bonjour ?"))
				.isInstanceOf(ConflictException.class);
		assertThatThrownBy(() -> supportService.updateStatus(5L, TicketStatus.OPEN))
				.isInstanceOf(ConflictException.class);
	}
}
