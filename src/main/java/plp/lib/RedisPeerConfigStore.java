package plp.lib;

import com.ipoxo.plcore.lib.Log;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.params.ScanParams;
import redis.clients.jedis.resps.ScanResult;

import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public class RedisPeerConfigStore implements PeerConfigStore
{
  // Peers are stored under their bare device GUID, as sets
  private static final String PEER_PATTERN = "????????-????-????-????-????????????";

  @Override
  public void writePeerConfig(String peer, String config)
  {
    try (Jedis jedis = new Jedis("localhost", 6379))
    {
      jedis.sadd(peer, config);
    }
    catch (Exception e)
    {
      Log.e("[Redis] writePeerConfig: " + e.getMessage());
    }
  }

  @Override
  public Set<String> readPeerConfig(String peer)
  {
    try (Jedis jedis = new Jedis("localhost", 6379))
    {
      return jedis.smembers(peer);
    }
    catch (Exception e)
    {
      Log.e("[Redis] readPeerConfig: " + e.getMessage());
    }
    return null;
  }

  @Override
  public Map<String, Set<String>> listPeerConfigs()
  {
    Map<String, Set<String>> result = new TreeMap<>();
    try (Jedis jedis = new Jedis("localhost", 6379))
    {
      ScanParams params = new ScanParams().match(PEER_PATTERN).count(200);
      String cursor = ScanParams.SCAN_POINTER_START;
      do
      {
        ScanResult<String> page = jedis.scan(cursor, params, "set");
        for (String peer : page.getResult())
        {
          result.put(peer, jedis.smembers(peer));
        }
        cursor = page.getCursor();
      }
      while (!ScanParams.SCAN_POINTER_START.equals(cursor));
    }
    catch (Exception e)
    {
      Log.e("[Redis] listPeerConfigs: " + e.getMessage());
    }
    return result;
  }

  @Override
  public void deletePeerConfig(String peer)
  {
    try (Jedis jedis = new Jedis("localhost", 6379))
    {
      jedis.del(peer);
    }
    catch (Exception e)
    {
      Log.e("[Redis] deletePeerConfig: " + e.getMessage());
    }
  }
}
