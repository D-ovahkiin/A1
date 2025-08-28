package DrivingSchool.config;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.context.ApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;

import com.fasterxml.jackson.databind.ObjectMapper;

import DrivingSchool.mapper.UserMapper;
import cn.hutool.log.Log;
import cn.hutool.log.LogFactory;
import io.micrometer.common.util.StringUtils;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;

@ServerEndpoint(value = "/imserver/{token}")
@Component
public class WebSocketServer {

	private static ApplicationContext applicationContext;

	private static UserMapper usermapper;

	private static final CopyOnWriteArrayList<WebSocketSession> sessions = new CopyOnWriteArrayList<>();

	static Log log = LogFactory.get(WebSocketServer.class);
	/** 静态变量，用来记录当前在线连接数。应该把它设计成线程安全的。 */
	private static int onlineCount = 0;
	/** concurrent包的线程安全Set，用来存放每个客户端对应的MyWebSocket对象。 */
	private static ConcurrentHashMap<String, WebSocketServer> webSocketMap = new ConcurrentHashMap<>();
	/** 与某个客户端的连接会话，需要通过它来给客户端发送数据 */
	private Session session;
	/** 接收userId */
	private String userId = "";

	@OnOpen
	public void onOpen(Session session, @PathParam("token") String userId) throws IOException {
		this.session = session;
		this.userId = userId;
		if (webSocketMap.containsKey(userId)) {
			webSocketMap.remove(userId);
		}
		webSocketMap.put(userId, this);
		addOnlineCount();
		log.info("用户连接: " + userId + ", 当前在线人数为: " + getOnlineCount());
	}

	@OnClose
	public void onClose() {
		if (webSocketMap.containsKey(userId)) {
			webSocketMap.remove(userId);
			subOnlineCount();
		}
		log.info("用户退出: " + userId + ", 当前在线人数为: " + getOnlineCount());
	}

	@OnMessage
	public void onMessage(String message, Session session) {
		usermapper = SpringCtxUtils.getBean(UserMapper.class); // Spring框架来获取Bean对象
	}

	// 刷新消息通知
	public static void refreshAlert(WebSocketalert message) {
		for (WebSocketServer server : webSocketMap.values()) {
			try {
				List<String> userlist = message.getUserid();
				for(String item : userlist) {
					if(server.userId.equals(item)) {
						String tag = message.getTag();
						server.session.getBasicRemote().sendText(tag);
					}else {
						continue;
					}
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
	}

	// 送审后刷新登录用户审核界面
	public static void refreshList(String message) {
		for (WebSocketServer server : webSocketMap.values()) {
			try {
				if (server.session != null && server.session.isOpen()) {
					server.session.getBasicRemote().sendText(message);
				} else {
					log.warn("Session is null or closed for user: " + server.userId);
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
	}

	// 送审后再管理员获取主管界面弹出需要审核的通知
	public static void setMessagetoManager(WebSocketbound message) {
		try {

			for (WebSocketServer server : webSocketMap.values()) {
				if (server.session != null && server.session.isOpen()) {
					usermapper = SpringCtxUtils.getBean(UserMapper.class); // Spring框架来获取Bean对象
					String role = usermapper.getUserRole(server.userId);

					if (role.equals("仓库主管")) {
						ObjectMapper objectMapper = new ObjectMapper();
						String jsonMessage = objectMapper.writeValueAsString(message); // 发送 JSON 字符串
						server.session.getBasicRemote().sendText(jsonMessage);
					} else {
						continue;
					}
				} else {
					log.warn("用户的会话为空或已关闭: " + server.userId);
				}

			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public static synchronized int getOnlineCount() {
		return onlineCount;
	}

	public static synchronized void addOnlineCount() {
		WebSocketServer.onlineCount++;
	}

	public static synchronized void subOnlineCount() {
		WebSocketServer.onlineCount--;
	}

	public void sendMessage(String message) throws IOException {
		if (this.session != null && this.session.isOpen()) {
			this.session.getBasicRemote().sendText(message);
		} else {
			log.error("Session is null or closed for user: " + this.userId);
		}
	}

	public static void sendInfo(String message, @PathParam("userId") String userId) throws IOException {
		if (StringUtils.isNotBlank(userId) && webSocketMap.containsKey(userId)) {
			WebSocketServer server = webSocketMap.get(userId);
			if (server != null && server.session != null && server.session.isOpen()) {
				log.info("发送消息到: " + userId + "，报文: " + message);
				server.sendMessage(message);
			} else {
				log.error("Session is null or closed for user: " + userId);
			}
		} else {
			log.error("用户 " + userId + " 不在线！");
		}
	}

	public static void setApplicationContext(ConfigurableApplicationContext configurableApplicationContext) {
		WebSocketServer.applicationContext = applicationContext;
	}

}
