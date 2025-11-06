package edu.seg2105.edu.server.backend;

import java.util.Scanner;
import edu.seg2105.client.common.ChatIF;

public class ServerConsole implements ChatIF {
	private final EchoServer server;
	private final Scanner fromConsole = new Scanner(System.in);

	public ServerConsole(EchoServer server) {
		this.server = server;
	}

	public void accept() {
		try {
			while (true) {
				String line = fromConsole.nextLine();
				server.handleMessageFromServerUI(line);
			}
		} catch (Exception e) {
			System.out.println("Unexpected error while reading from console!");
		}
	}

	@Override
	public void display(String message) {
		System.out.println("> " + message);
	}
}