package plp.ui;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static j2html.TagCreator.*;

/** Devices (phones) known to the sync services, with their stored public key. */
public class KeePassDevicePage
{
  private static final String CARD =
    "max-width:1024px;margin:60px auto;padding:30px;" +
    "background:white;border:0.5px solid #c0c0c0;" +
    "border-radius:12px;box-shadow:0 2px 6px rgba(0,0,0,0.1);";

  public static String render(Map<String, Set<String>> peers)
  {
    return document(html(
      head(title("KeePass Devices")),
      body()
        .withStyle("font-family:Arial,Helvetica,sans-serif;background-color:#f5f5f5;")
        .with(
          div().withStyle(CARD).with(

            Nav.bar("/admin/keepass-device"),

            h1("KeePass Devices").withStyle("text-align:center;margin-bottom:8px;"),

            p("Public keys of the phones that synchronized with this service." +
              "A phone signs every sync request with its device key; if the key stored here is outdated " +
              "(e.g. after reinstalling the app), the request is ignored. Delete the entry, " +
              "the service then requests the current key on the next sync. " +
              "The device ID is shown in the app under Setup.")
              .withStyle("font-size:13px;color:#555;margin-bottom:24px;line-height:1.5;"),

            div().withStyle("display:flex;gap:10px;align-items:center;margin-bottom:12px;").with(
              input().withType("text").withId("device-search")
                .withPlaceholder("Search device ID…")
                .withStyle(
                  "flex:1;padding:7px 12px;font-size:13px;" +
                  "border:1px solid #ddd;border-radius:6px;background:#fafafa;")
                .attr("oninput", "filterDevices()")
            ),

            peers.isEmpty()
              ? p("No devices yet.").withStyle("color:#888;font-size:13px;")
              : div().withStyle("border:1px solid #eee;border-radius:8px;margin-bottom:16px;")
                  .with(table()
                    .withStyle("width:100%;border-collapse:collapse;font-size:13px;")
                    .with(
                      thead(tr()
                        .withStyle("background:#f0f0f0;text-align:left;")
                        .with(
                          th("Device ID").withStyle("padding:8px 10px;"),
                          th("Public key (x)").withStyle("padding:8px 10px;"),
                          th("").withStyle("padding:8px 10px;")
                        )
                      ),
                      tbody().withId("device-tbody").with(
                        each(peers.entrySet(), entry -> tr()
                          .withStyle("border-top:1px solid #eee;")
                          .attr("data-peer", entry.getKey())
                          .with(
                            td(entry.getKey()).withStyle("padding:8px 10px;font-family:monospace;"),
                            td().withStyle("padding:8px 10px;font-family:monospace;color:#555;")
                              .with(each(keysOf(entry.getValue()), key -> div(key))),
                            td().withStyle("padding:8px 10px;white-space:nowrap;text-align:right;").with(
                              form().withMethod("post").withAction("/admin/keepass-device/delete")
                                .withStyle("display:inline;")
                                .with(
                                  input().withType("hidden").withName("peer").withValue(entry.getKey()),
                                  button("Delete").withType("submit")
                                    .withStyle("font-size:12px;color:#cc0000;background:none;" +
                                               "border:none;cursor:pointer;padding:0;")
                                    .attr("onclick", "return confirm('Delete the key of device " +
                                                     esc(entry.getKey()) + "?')")
                                )
                            )
                          )
                        )
                      )
                    ))
          ),
          script(rawHtml(
            "function filterDevices(){\n" +
            "  var q=document.getElementById('device-search').value.toLowerCase();\n" +
            "  document.querySelectorAll('#device-tbody tr').forEach(function(tr){\n" +
            "    tr.style.display=tr.dataset.peer.toLowerCase().includes(q)?'':'none';\n" +
            "  });\n" +
            "}\n"
          )),
          Nav.footer()
        )
    ));
  }

  /** Start of publ_x of each stored config (Redis may hold more than one). */
  private static List<String> keysOf(Set<String> configs)
  {
    List<String> keys = new ArrayList<>();
    if (configs == null)
    {
      return keys;
    }
    for (String config : configs)
    {
      try
      {
        String x = new JSONObject(config).optString("publ_x", "");
        keys.add(x.length() > 16 ? x.substring(0, 16) + "…" : x);
      }
      catch (Exception e)
      {
        keys.add("(unreadable)");
      }
    }
    return keys;
  }

  private static String esc(String s)
  {
    return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("'", "\\'");
  }
}
