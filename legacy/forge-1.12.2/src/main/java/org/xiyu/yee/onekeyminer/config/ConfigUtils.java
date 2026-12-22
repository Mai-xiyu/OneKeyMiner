package org.xiyu.yee.onekeyminer.config;

import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.xiyu.yee.onekeyminer.Onekeyminer;

@Mod.EventBusSubscriber(modid = Onekeyminer.MODID, value = Side.CLIENT)
public class ConfigUtils {
    // GuiConfig writes the Forge properties before posting this event. Reloading from disk
    // here would discard the edits before the runtime values and files can be updated.
    @SubscribeEvent
    public static void onConfigChanged(ConfigChangedEvent.PostConfigChangedEvent event) {
        if (!Onekeyminer.MODID.equals(event.getModID())) return;
        if (ClientConfig.getConfig().hasChanged()) ClientConfig.applySettings();
        if (CommonConfig.getConfig().hasChanged()) CommonConfig.applySettings();
        if (ServerConfig.getConfig().hasChanged()) ServerConfig.applySettings();
    }

    /**
     * 保存配置到文件
     */
    public static void saveConfig(Object spec) {
        try {
            CommonConfig.save();
            ServerConfig.save();
            ClientConfig.save();
            Onekeyminer.LOGGER.info("配置已成功保存");
        } catch (Exception e) {
            Onekeyminer.LOGGER.error("保存配置时发生错误: {}", e.getMessage(), e);
        }
    }

    /**
     * 加载配置(如果需要)
     */
    public static void loadConfig(Object spec) {
        try {
            // 在1.12.2中,配置在init时已经加载
            Onekeyminer.LOGGER.info("配置加载完成");
        } catch (Exception e) {
            Onekeyminer.LOGGER.error("加载配置时发生错误: {}", e.getMessage(), e);
        }
    }
} 