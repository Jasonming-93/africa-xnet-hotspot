package com.et.hotspot;

import com.et.hotspot.common.SnmpUtils;
import org.mybatis.spring.annotation.MapperScan;
import org.mybatis.spring.boot.autoconfigure.MybatisAutoConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.io.IOException;

@MapperScan("com.et.hotspot.mapper")
@SpringBootApplication
@EnableScheduling
public class HotspotApplication {

	public static void main(String[] args) throws IOException {

		SpringApplication.run(HotspotApplication.class, args);

	}

}
