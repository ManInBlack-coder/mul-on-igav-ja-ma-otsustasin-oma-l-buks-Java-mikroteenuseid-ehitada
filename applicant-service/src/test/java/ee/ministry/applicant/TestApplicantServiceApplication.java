package ee.ministry.applicant;

import org.springframework.boot.SpringApplication;

public class TestApplicantServiceApplication {

	public static void main(String[] args) {
		SpringApplication.from(ApplicantServiceApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
