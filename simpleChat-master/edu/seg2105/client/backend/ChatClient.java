// This file contains material supporting section 3.7 of the textbook:
// "Object Oriented Software Engineering" and is issued under the open-source
// license found at www.lloseng.com 

package edu.seg2105.client.backend;

import ocsf.client.*;

import java.io.*;

import edu.seg2105.client.common.*;

/**
 * This class overrides some of the methods defined in the abstract superclass
 * in order to give more functionality to the client.
 *
 * @author Dr Timothy C. Lethbridge
 * @author Dr Robert Lagani&egrave;
 * @author Fran&ccedil;ois B&eacute;langer
 */
public class ChatClient extends AbstractClient {
	// Instance variables **********************************************

	/**
	 * The interface type variable. It allows the implementation of the display
	 * method in the client.
	 */
	ChatIF clientUI;
	private final String loginId;

	// Constructors ****************************************************

	/**
	 * Constructs an instance of the chat client.
	 *
	 * @param host     The server to connect to.
	 * @param port     The port number to connect on.
	 * @param clientUI The interface type variable.
	 */

	public ChatClient(String loginId, String host, int port, ChatIF clientUI) throws IOException {
		super(host, port);
		this.clientUI = clientUI;
		this.loginId = loginId;
		openConnection();
	}

	// Instance methods ************************************************

	/**
	 * This method handles all data that comes in from the server.
	 *
	 * @param msg The message from the server.
	 */
	public void handleMessageFromServer(Object msg) {
		clientUI.display(msg.toString());

	}

	/**
	 * This method handles all data coming from the UI
	 *
	 * @param message The message from the UI.
	 */
	public void handleMessageFromClientUI(String message) {
		try {
			if (message.startsWith("#")) {
				handleCommand(message.trim());
				return;
			} else {
				sendToServer(message);
			}
		} catch (IOException e) {
			clientUI.display("Could not send message to server.  Terminating client.");
			quit();
		}
	}

	private void handleCommand(String command) throws IOException {
		String[] parts = command.split("\\s+", 2);
		String cmd = parts[0].toLowerCase();

		switch (cmd) {
		case "#quit":
			quit();
			break;

		case "#logoff":
			if (isConnected()) {
				closeConnection();
				clientUI.display("Logged off.");
			} else {
				clientUI.display("Already logged off.");
			}
			break;

		case "#sethost":
			if (isConnected()) {
				clientUI.display("Error: You must log off before setting host.");
			} else if (parts.length < 2) {
				clientUI.display("Usage: #sethost <host>");
			} else {
				setHost(parts[1]);
				clientUI.display("Host set to " + getHost());
			}
			break;

		case "#setport":
			if (isConnected()) {
				clientUI.display("Error: You must log off before setting port.");
			} else if (parts.length < 2) {
				clientUI.display("Usage: #setport <port>");
			} else {
				try {
					int p = Integer.parseInt(parts[1]);
					setPort(p);
					clientUI.display("Port set to " + getPort());
				} catch (NumberFormatException nfe) {
					clientUI.display("Invalid port.");
				}
			}
			break;

		case "#login":
			if (isConnected()) {
				clientUI.display("Error: Already connected.");
			} else {
				openConnection();
				clientUI.display("Connected.");
			}
			break;

		case "#gethost":
			clientUI.display(getHost());
			break;

		case "#getport":
			clientUI.display(String.valueOf(getPort()));
			break;

		default:
			clientUI.display("Unknown command: " + command);
		}
	}

	/**
	 * This method terminates the client.
	 */
	public void quit() {
		try {
			closeConnection();
		} catch (IOException e) {
		}
		System.exit(0);
	}

	@Override
	protected void connectionException(Exception exception) {
		clientUI.display("The server has shut down");
		System.exit(0);
	}

	@Override
	protected void connectionClosed() {
		clientUI.display("Connection closed");
	}

	@Override
	protected void connectionEstablished() {
		try {
			sendToServer("#login " + loginId);
		} catch (IOException e) {
			clientUI.display("Failed to send login: " + e.getMessage());
		}
	}

}
//End of ChatClient class
