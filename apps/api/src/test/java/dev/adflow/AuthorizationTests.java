package dev.adflow;

import java.util.UUID;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.*;
import org.springframework.http.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.test.context.TestPropertySource;
import org.springframework.web.bind.annotation.*;
import static org.assertj.core.api.Assertions.assertThat;

@TestPropertySource(properties = "adflow.auth.dev-login=true")
@Import(AuthorizationTests.Endpoints.class)
class AuthorizationTests extends IntegrationTest {
 @Autowired JdbcTemplate jdbc;
 UUID team = UUID.randomUUID(), other = UUID.randomUUID(), assigned = UUID.randomUUID(), unassigned = UUID.randomUUID(), foreign = UUID.randomUUID();
 String csrf;
 @BeforeEach void setup() {
  jdbc.update("insert into teams (id,name) values (?, '팀'), (?, '다른 팀')", team, other);
  UUID client = UUID.randomUUID(), otherClient = UUID.randomUUID();
  jdbc.update("insert into clients (id,team_id,name) values (?,?,'고객'), (?,?,'다른 고객')",client,team,otherClient,other);
  jdbc.update("insert into brands (id,client_id,name) values (?,?,'담당'), (?,?,'비담당'), (?,?,'외부')",assigned,client,unassigned,client,foreign,otherClient);
  for (String role : new String[]{"TEAM_LEAD", "PUBLISHER", "REVIEWER"}) {
   UUID user = UUID.randomUUID();
   jdbc.update("insert into users (id,display_name,email) values (?,?,?)",user,role,role+"@example.com");
   jdbc.update("insert into memberships (team_id,user_id,role) values (?,?,?)",team,user,role);
   if (!role.equals("TEAM_LEAD")) jdbc.update("insert into brand_assignees (brand_id,user_id) values (?,?)",assigned,user);
  }
  csrf = restTestClient.get().uri("/api/actuator/health").exchange().expectStatus().isOk().returnResult(String.class).getResponseHeaders().get(HttpHeaders.SET_COOKIE).stream().filter(c -> c.startsWith("XSRF-TOKEN=")).findFirst().orElseThrow().split(";",2)[0].substring(11);
 }
 String login(String role) {
  var response = restTestClient.post().uri("/api/auth/dev-login").contentType(org.springframework.http.MediaType.APPLICATION_JSON).cookie("XSRF-TOKEN",csrf).header("X-XSRF-TOKEN",csrf).body("{\"email\":\""+role+"@example.com\"}").exchange().expectStatus().isOk().returnResult(String.class);
  return response.getResponseHeaders().get(HttpHeaders.SET_COOKIE).stream().filter(c -> c.startsWith("SESSION=")).findFirst().orElseThrow().split(";",2)[0].substring(8);
 }
 int get(String path, String session) { return restTestClient.get().uri(path).cookie("SESSION",session).exchange().returnResult(String.class).getStatus().value(); }
 int write(UUID id, String session) { return restTestClient.post().uri("/api/test/brands/"+id).cookie("SESSION",session).cookie("XSRF-TOKEN",csrf).header("X-XSRF-TOKEN",csrf).exchange().returnResult(String.class).getStatus().value(); }
 @Test void roleRestriction() {
  String lead=login("TEAM_LEAD"), publisher=login("PUBLISHER"), reviewer=login("REVIEWER");
  assertThat(get("/api/test/lead",lead)).isEqualTo(200);
  assertThat(get("/api/test/lead",publisher)).isEqualTo(403);
  assertThat(get("/api/test/lead",reviewer)).isEqualTo(403);
  assertThat(get("/api/test/publish",publisher)).isEqualTo(200);
  assertThat(get("/api/test/publish",reviewer)).isEqualTo(403);
 }
 @Test void brandWriteRestriction() {
  String lead=login("TEAM_LEAD"), publisher=login("PUBLISHER"), reviewer=login("REVIEWER");
  for (String session : new String[]{lead,publisher,reviewer}) {
   assertThat(write(foreign,session)).isEqualTo(404);
   assertThat(write(UUID.randomUUID(),session)).isEqualTo(404);
   assertThat(write(assigned,session)).isEqualTo(200);
  }
  assertThat(write(unassigned,lead)).isEqualTo(200);
  assertThat(write(unassigned,publisher)).isEqualTo(403);
  assertThat(write(unassigned,reviewer)).isEqualTo(403);
 }
 @TestConfiguration static class Endpoints { @Bean TestController testController(dev.adflow.team.RoleAccess roles, dev.adflow.brand.BrandAccess brands) { return new TestController(roles, brands); } }
 @RestController static class TestController {
  private final dev.adflow.team.RoleAccess roles;
  private final dev.adflow.brand.BrandAccess brands;
  TestController(dev.adflow.team.RoleAccess roles, dev.adflow.brand.BrandAccess brands) { this.roles = roles; this.brands = brands; }
  @GetMapping("/api/test/lead") void lead(Authentication auth) { roles.require(UUID.fromString(auth.getName()), "TEAM_LEAD"); }
  @GetMapping("/api/test/publish") void publish(Authentication auth) { roles.require(UUID.fromString(auth.getName()), "TEAM_LEAD", "PUBLISHER"); }
  @PostMapping("/api/test/brands/{id}") void brand(Authentication auth, @PathVariable UUID id) { brands.requireWrite(id); }
 }
}
