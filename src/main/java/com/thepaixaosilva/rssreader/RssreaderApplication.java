package com.thepaixaosilva.rssreader;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@SpringBootApplication
@EnableAspectJAutoProxy
public class RssreaderApplication {

	public static void main(String[] args) {
		SpringApplication.run(RssreaderApplication.class, args);
	}

}
