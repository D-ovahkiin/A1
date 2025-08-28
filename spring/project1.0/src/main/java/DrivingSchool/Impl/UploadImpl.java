package DrivingSchool.Impl;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import DrivingSchool.config.AppConfig;
import DrivingSchool.service.UploadService;


@Service
public class UploadImpl implements UploadService{

	@Autowired
	private AppConfig appConfig;

	@Override
	public String uploadImage(MultipartFile file) {
		try {
			// 创建目录
			File dir = new File(appConfig.getDir());
			if (!dir.exists()) {
				dir.mkdirs();
			}
			// 生成唯一文件名
			String uuid = UUID.randomUUID().toString();
			String shortUuid = uuid.replaceAll("-", "").substring(0, 12);
			String originalFilename = file.getOriginalFilename();
			String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
			String newFileName = shortUuid + extension;

			// 保存文件到指定路径
			Path filePath = Paths.get(appConfig.getDir(), newFileName);
			file.transferTo(filePath);

			// 返回文件访问 URL
			String rusult = appConfig.getUrl() + newFileName;
			System.out.println(appConfig.getUrl() + newFileName);
			// String rusult = newFileName;
			return rusult;

		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}



}
