package io.github.emberbocor.speardispensers;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;

@Mod(SpearDispensers.MODID)
public class SpearDispensers {
    public static final String MODID = "speardispensers";
    public static final Logger LOGGER = LogUtils.getLogger();

    public SpearDispensers(IEventBus modEventBus, ModContainer modContainer) {
    }
}
