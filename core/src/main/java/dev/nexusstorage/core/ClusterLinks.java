package dev.nexusstorage.core;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/** One registry per world, owned by the server thread. LINK never creates a DATA route. */
public final class ClusterLinks {
    public static final int PORTS = 4;
    public enum Socket { CENTRAL_LINK, SERVER_LINK, DATA, POWER }
    public enum Section { COPPER, FIBER, ADVANCED_FIBER, QUANTUM_FIBER, SWITCH, BRANCH }
    public enum Result { CONNECTED, UNCHANGED, WRONG_ENDPOINTS, INVALID_PATH, PORT_BUSY, SERVER_BUSY }

    public record Endpoint(UUID device, Socket socket, int port) {
        public Endpoint {
            Objects.requireNonNull(device);
            Objects.requireNonNull(socket);
            if (port < 1 || (socket == Socket.CENTRAL_LINK && port > PORTS)
                    || (socket == Socket.SERVER_LINK && port != 1))
                throw new IllegalArgumentException("Invalid port");
        }
    }

    private final Map<Endpoint, UUID> servers = new HashMap<>();
    private final Map<UUID, Endpoint> owners = new HashMap<>();

    /** The world adapter supplies the verified sockets and physical path in either direction. */
    public Result connect(Endpoint a, Endpoint b, List<Section> path) {
        Endpoint hub = a.socket == Socket.CENTRAL_LINK ? a : b;
        Endpoint node = hub == a ? b : a;
        if (hub.socket != Socket.CENTRAL_LINK || node.socket != Socket.SERVER_LINK
                || hub.device.equals(node.device) || owners.containsKey(hub.device)
                || isCentral(node.device)) return Result.WRONG_ENDPOINTS;
        if (path.isEmpty() || path.stream().anyMatch(s -> s != Section.FIBER
                && s != Section.ADVANCED_FIBER && s != Section.QUANTUM_FIBER))
            return Result.INVALID_PATH;
        UUID current = servers.get(hub);
        if (node.device.equals(current)) return Result.UNCHANGED;
        if (current != null) return Result.PORT_BUSY;
        if (owners.containsKey(node.device)) return Result.SERVER_BUSY;
        servers.put(hub, node.device);
        owners.put(node.device, hub);
        return Result.CONNECTED;
    }

    private boolean isCentral(UUID id) {
        for (int i = 1; i <= PORTS; i++)
            if (servers.containsKey(new Endpoint(id, Socket.CENTRAL_LINK, i))) return true;
        return false;
    }

    /** Only a confirmed removal detaches a server. An unloaded server remains bound. */
    public boolean disconnect(Endpoint hub, UUID expectedServer) {
        if (!servers.remove(hub, expectedServer)) return false;
        owners.remove(expectedServer, hub);
        return true;
    }

    /** The input contains only online servers, with CPU and NIC limits already applied. */
    public int capacity(UUID central, Map<UUID, Integer> onlineDataChannels) {
        var budgets = new java.util.ArrayList<Integer>(PORTS);
        for (int i = 1; i <= PORTS; i++) {
            UUID id = servers.get(new Endpoint(central, Socket.CENTRAL_LINK, i));
            if (id != null) budgets.add(onlineDataChannels.getOrDefault(id, 0));
        }
        return budgets.isEmpty() ? 0 : Network.cluster(budgets);
    }
}
