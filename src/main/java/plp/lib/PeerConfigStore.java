package plp.lib;

import java.util.Map;
import java.util.Set;

public interface PeerConfigStore
{
  void writePeerConfig(String peer, String config);
  Set<String> readPeerConfig(String peer);

  /** All stored peers (device GUID) with their configs, sorted by peer. */
  Map<String, Set<String>> listPeerConfigs();

  /** Removes the peer; the service requests its key again on the next sync. */
  void deletePeerConfig(String peer);
}
