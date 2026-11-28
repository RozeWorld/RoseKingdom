package com.roseworld.core.pack;
import com.roseworld.api.pack.ResourcePackService;
import org.bukkit.entity.Player;
import java.util.HexFormat;
public final class PaperResourcePacks implements ResourcePackService {
    private final String url;
    private final byte[] hash;
    public PaperResourcePacks(String url,String sha1) {
        this.url=url;
        this.hash=sha1.isBlank()?null:HexFormat.of().parseHex(sha1);
        if(hash!=null && hash.length!=20) throw new IllegalArgumentException("Expected SHA-1");
    }
    public boolean configured(){return !url.isBlank();}
    public void send(Player player){if(configured()) player.setResourcePack(url,hash);}
}
