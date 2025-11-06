package edu.seg2105.edu.server.backend;
// This file contains material supporting section 3.7 of the textbook:

// "Object Oriented Software Engineering" and is issued under the open-source
// license found at www.lloseng.com 

import ocsf.server.*;

/**
 * This class overrides some of the methods in the abstract superclass in order
 * to give more functionality to the server.
 *
 * @author Dr Timothy C. Lethbridge
 * @author Dr Robert Lagani&egrave;re
 * @author Fran&ccedil;ois B&eacute;langer
 * @author Paul Holden
 */
public class EchoServer extends AbstractServer {
	// Class variables *************************************************

	/**
	 * The default port to listen on.
	 */
	final public static int DEFAULT_PORT = 5555;

	// Constructors ****************************************************

	/**
	 * Constructs an instance of the echo server.
	 *
	 * @param port The port number to connect on.
	 */
	public EchoServer(int port) {
		super(port);
	}

	// Instance methods ************************************************

	/**
	 * This method handles any messages received from the client.
	 *
	 * @param msg    The message received from the client.
	 * @param client The connection from which the message originated.
	 */
	@Override
	protected void handleMessageFromClient(Object msg, ocsf.server.ConnectionToClient client) {
		if (!(msg instanceof String))
			return;
		String line = ((String) msg).trim();

		Object idObj = client.getInfo("loginid");
		if (idObj == null) {
			if (line.toLowerCase().startsWith("#login ")) {
				String loginId = line.substring(7).trim();
				System.out.println("Message received: #login " + loginId + " from null.");
				if (loginId.isEmpty()) {
					try {
						client.sendToClient("ERROR: login id required.");
					} catch (Exception ignored) {
					}
					try {
						client.close();
					} catch (Exception ignored) {
					}
					return;
				}
				client.setInfo("loginid", loginId);
				try {
					client.sendToClient(loginId + " has logged on.");
				} catch (Exception ignored) {
				}
				System.out.println(loginId + " has logged on.");
				return;
			} else {
				try {
					client.sendToClient("ERROR: You must login first.");
				} catch (Exception ignored) {
				}
				try {
					client.close();
				} catch (Exception ignored) {
				}
				return;
			}
		}

		String loginId = idObj.toString();
		System.out.println("Message received: " + line + " from " + loginId + ".");
		sendToAllClients(loginId + " > " + line);
	}

	/**
	 * This method overrides the one in the superclass. Called when the server
	 * starts listening for connections.
	 */
	protected void serverStarted() {
		System.out.println("Server listening for clients on port " + getPort());
	}

	/**
	 * This method overrides the one in the superclass. Called when the server stops
	 * listening for connections.
	 */
	protected void serverStopped() {
		System.out.println("Server has stopped listening for connections.");
	}

	// Class methods ***************************************************
	private void handleServerCommand(String cmdLine) {
		String[] parts = cmdLine.split("\\s+", 2);
		String cmd = parts[0].toLowerCase();

		try {
			switch (cmd) {
			case "#quit":
				close();
				System.exit(0);
				break;

			case "#stop":
				stopListening();
				System.out.println("Server has stopped listening for connections.");
				break;

			case "#close":
				close();
				System.out.println("Server closed and clients disconnected.");
				break;

			case "#setport":
				if (parts.length < 2) {
					System.out.println("Usage: #setport <port>");
					break;
				}
				if (isListening()) {
					System.out.println("Error: close the server before changing port.");
					break;
				}
				setPort(Integer.parseInt(parts[1]));
				System.out.println("Port set to " + getPort());
				break;

			case "#start":
				if (isListening()) {
					System.out.println("Already listening.");
					break;
				}
				listen();
				break;

			case "#getport":
				System.out.println(getPort());
				break;

			default:
				System.out.println("Unknown server command: " + cmdLine);
			}
		} catch (Exception e) {
			System.out.println("Command failed: " + e.getMessage());
		}
	}

	public void handleMessageFromServerUI(String line) {
		if (line.startsWith("#")) {
			handleServerCommand(line.trim());
		} else {
			System.out.println("SERVER MESSAGE> " + line);
			sendToAllClients("SERVER MESSAGE> " + line);
		}
	}

	/**
	 * This method is responsible for the creation of the server instance (there is
	 * no UI in this phase).
	 *
	 * @param args[0] The port number to listen on. Defaults to 5555 if no argument
	 *                is entered.
	 */
	public static void main(String[] args) {
		int port = 0; // Port to listen on

		try {
			port = Integer.parseInt(args[0]); // Get port from command line
		} catch (Throwable t) {
			port = DEFAULT_PORT; // Set port to 5555
		}

		EchoServer sv = new EchoServer(port);

		try {
			sv.listen(); // Start listening for connections
			new edu.seg2105.edu.server.backend.ServerConsole(sv).accept();
		} catch (Exception ex) {
			System.out.println("ERROR - Could not listen for clients!");
		}
	}

	@Override
	protected void clientConnected(ConnectionToClient client) {
		System.out.println("A new client has connected to the server.");
	}

	@Override
	protected void clientDisconnected(ConnectionToClient client) {
		Object id = client.getInfo("loginid");
		if (id != null)
			System.out.println(id.toString() + " has disconnected.");
		else
			System.out.println("null has disconnected.");
		super.clientDisconnected(client);
	}

}
//End of EchoServer class
