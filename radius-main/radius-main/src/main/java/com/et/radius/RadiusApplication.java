package com.et.radius;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@MapperScan("com.et.radius.mapper")
@SpringBootApplication
public class RadiusApplication {

	public static void main(String[] args) {
//		FastAutoGenerator.create("jdbc:mysql://161.97.149.22:3306/radius?serverTimezone=UTC", "radius", "radius")
//				.globalConfig(builder -> {
//					builder.author("kang") // 作者
//							.outputDir(System.getProperty("user.dir") + "/src/main/java"); // 生成目录
//				})
//				.packageConfig(builder -> {
//					builder.parent("com.et.radius") // 包名
//							.entity("entity")
//							.mapper("mapper")
//							.xml("mapper.xml");
//				})
//				.strategyConfig(builder -> {
//					builder.addInclude("nas", "radacct", "radcheck","radgroupcheck","radgroupreply","radpostauth","radreply","radusergroup") // 指定要生成的表
//							.entityBuilder().enableLombok(); // 使用 Lombok 简化实体类
//				})
//				.execute();

		SpringApplication.run(RadiusApplication.class, args);
	}

}


