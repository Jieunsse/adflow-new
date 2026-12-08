package dev.adflow.demo;

import java.util.UUID;
import java.time.Clock;
import java.time.ZoneOffset;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import dev.adflow.team.NotificationService;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/demo")
class DemoController {
	private final JdbcTemplate jdbc;
	private final Clock clock;
	private final NotificationService notifications;
	DemoController(JdbcTemplate jdbc, Clock clock, NotificationService notifications) { this.jdbc = jdbc; this.clock = clock; this.notifications = notifications; }

	@PostMapping("/start")
	@Transactional
	ResponseEntity<Void> start(HttpServletRequest request) {
		var current = SecurityContextHolder.getContext().getAuthentication();
		if (current == null || current instanceof org.springframework.security.authentication.AnonymousAuthenticationToken) {
			UUID userId = UUID.randomUUID();
			UUID teamId = UUID.randomUUID();
			jdbc.update("insert into users (id, display_name, guest, last_seen_at) values (?, '김지은', true, ?)", userId, java.time.OffsetDateTime.ofInstant(clock.instant(), ZoneOffset.UTC));
			jdbc.update("insert into teams (id, name, demo) values (?, '김지은의 데모 팀', true)", teamId);
			jdbc.update("insert into memberships (team_id, user_id, role) values (?, ?, 'TEAM_LEAD')", teamId, userId);
			seedBrands(teamId, userId);
			var authentication = new UsernamePasswordAuthenticationToken(userId.toString(), null, java.util.List.of());
			SecurityContext context = SecurityContextHolder.createEmptyContext();
			context.setAuthentication(authentication);
			SecurityContextHolder.setContext(context);
			request.getSession(true).setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context);
		}
		return ResponseEntity.ok().build();
	}

	private void seedBrands(UUID teamId, UUID leadId) {
		UUID publisherId = UUID.randomUUID();
		jdbc.update("insert into users (id, display_name, guest, last_seen_at) values (?, '박서준', true, ?)", publisherId, java.time.OffsetDateTime.ofInstant(clock.instant(), ZoneOffset.UTC));
		jdbc.update("insert into memberships (team_id, user_id, role) values (?, ?, 'PUBLISHER')", teamId, publisherId);
		UUID clientOne = UUID.randomUUID();
		UUID clientTwo = UUID.randomUUID();
		jdbc.update("insert into clients (id, team_id, name) values (?, ?, '모모컴퍼니')", clientOne, teamId);
		jdbc.update("insert into clients (id, team_id, name) values (?, ?, '하루생활')", clientTwo, teamId);
		UUID momoCoffee = seedBrand(clientOne, "모모커피", leadId);
		UUID hariWorkshop = seedBrand(clientOne, "하루공방", leadId);
		UUID todayFlower = seedBrand(clientTwo, "오늘의꽃", leadId);
		assign(todayFlower, publisherId);
		seedBrand(clientTwo, "숲속베이커리", publisherId);
		notifications.create(leadId, momoCoffee, "실험 2건이 게재 승인을 기다려요", "/app/approvals", clock.instant().minus(java.time.Duration.ofMinutes(10)), false);
		notifications.create(leadId, hariWorkshop, "광고비가 하루 예산의 2배를 넘어 멈췄어요", "/app/brands", clock.instant().minus(java.time.Duration.ofHours(1)), false);
		notifications.create(leadId, momoCoffee, "첫 3초 문구 실험이 판정됐어요", "/app/experiments", clock.instant().minus(java.time.Duration.ofDays(1)), true);
	}

	private UUID seedBrand(UUID clientId, String name, UUID assigneeId) {
		UUID brandId = UUID.randomUUID();
		jdbc.update("insert into brands (id, client_id, name, budget_cap_krw) values (?, ?, ?, 1000000)", brandId, clientId, name);
		jdbc.update("insert into brand_assignees (brand_id, user_id) values (?, ?)", brandId, assigneeId);
		jdbc.update("insert into products (id, brand_id, name) values (?, ?, ?)", UUID.randomUUID(), brandId, name + " 상품");
		return brandId;
	}

	private void assign(UUID brandId, UUID userId) {
		jdbc.update("insert into brand_assignees (brand_id, user_id) values (?, ?)", brandId, userId);
	}
}
