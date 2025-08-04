package com.medicare;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;


@SpringBootApplication
public class MedicareApplication {

	public static void main(String[] args) {
	    System.setProperty("org.apache.tomcat.util.http.fileupload.FileUploadBase.FileCountMax", "100");

		SpringApplication.run(MedicareApplication.class, args);
	}
	

}
