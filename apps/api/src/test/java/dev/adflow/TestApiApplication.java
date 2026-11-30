package dev.adflow;

import org.springframework.boot.SpringApplication;

/** E2E용 기동점. `./gradlew bootTestRun`이 매번 새 Postgres 컨테이너로 앱을 띄워서, 다른 작업 폴더와 DB를 같이 쓰지 않는다. */
public class TestApiApplication {

	public static void main(String[] args) {
		SpringApplication.from(ApiApplication::main).with(ApiApplicationTests.Containers.class).run(args);
	}
}
