package DrivingSchool.controller.system;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.channels.Channels;
import java.nio.channels.FileChannel;
import java.nio.channels.WritableByteChannel;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import DrivingSchool.controller.vo.Uploadimage;
import DrivingSchool.service.UploadService;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;

@RestController
public class UploadController {
	@Autowired
	private UploadService uploadService;

	@Autowired
	private Uploadimage appConfig;

	// 上传图片
	@CrossOrigin(origins = "*")
	@PostMapping(value = "/commodity/addImage")
	public String image(@RequestParam MultipartFile file, Model model) {
		try {
			String imagePath = uploadService.uploadImage(file);
			if (imagePath != null) {
				return imagePath;
			} else {
				return null;
			}
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}

		// String imagePath = userService.uploadImage(file);
		// System.out.println(imagePath);
		// model.addAttribute(imagePath);
		// model.addAttribute(userService.getUploadedImages());
	}

	// 图片回显
	@CrossOrigin(origins = "*")
	public void downloadImage(@PathVariable String fileName, HttpServletResponse response) {
		String path = appConfig.getDir() + "/" + fileName; // 文件路径
		FileInputStream is = null; // 创建一个空的实现对象
		try {
			File file = new File(path);
			if (!file.exists()) {
				throw new RuntimeException();
			}
			long length = file.length();
			is = new FileInputStream(file);

			// 控制图片大小
			// byte[] content = new byte[(int) length];
			// is.read(content);
			// response.getOutputStream().write(content);
			// response.setHeader("Access-Control-Expose-Headers", "Content-Disposition");
			// response.setHeader("Content-Type", "application/octet-stream");

			//
			ServletOutputStream outputStream = response.getOutputStream();
			channelCopy(is.getChannel(), Channels.newChannel(outputStream), 0, length);
			outputStream.flush();
			outputStream.close();
		} catch (Exception e) {

		} finally {
			if (is != null) {
				try {
					is.close();
				} catch (IOException e) {

				}
			}
		}
	}

	private static void channelCopy(FileChannel readableChannel, WritableByteChannel writableByteChannel, long position,
			long size) {
		try {
			if (writableByteChannel.isOpen()) {
				readableChannel.transferTo(position, size, writableByteChannel);
			}
		} catch (Exception e) {

		} finally {
			try {
				readableChannel.close();
				writableByteChannel.close();
			} catch (IOException e) {

			}
		}
	}

}
