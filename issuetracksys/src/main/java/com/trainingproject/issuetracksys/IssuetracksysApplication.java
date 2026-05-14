package com.trainingproject.issuetracksys;

import com.trainingproject.issuetracksys.ui.MainFrame;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import java.awt.EventQueue;

@SpringBootApplication
public class IssuetracksysApplication {

	public static void main(String[] args) {
		ConfigurableApplicationContext context = new SpringApplicationBuilder(IssuetracksysApplication.class)
				.headless(false)
				.run(args);

		EventQueue.invokeLater(() -> {
			MainFrame mainFrame = context.getBean(MainFrame.class);
			mainFrame.showFrame();
		});
	}
}
