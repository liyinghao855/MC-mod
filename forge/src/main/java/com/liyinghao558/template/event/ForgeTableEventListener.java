package com.liyinghao558.template.event;

import com.liyinghao558.template.TemplateMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;

@Mod.EventBusSubscriber(modid = TemplateMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ForgeTableEventListener {
    // 存储玩家在锻造台上的时间
    private static final Map<Player, Integer> playerForgeTableTime = new HashMap<>();
    // 存储玩家是否开启了飞行模式（取消铁砧砸）
    private static final Map<Player, Boolean> playerFlightMode = new HashMap<>();
    // 存储玩家的倒计时
    private static final Map<Player, Integer> playerCountdown = new HashMap<>();
    // 按键绑定
    public static KeyMapping flightModeKey;

    @Mod.EventBusSubscriber(modid = TemplateMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static class ClientEvents {


        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            // 处理按键输入
            if (event.phase == TickEvent.Phase.END) {
                if (flightModeKey != null && flightModeKey.isDown()) {
                    LocalPlayer player = Minecraft.getInstance().player;
                    if (player != null) {
                        // 检查玩家是否站在锻造台上，并且没有正在进行的倒计时
                        if (player.level().getBlockState(player.blockPosition().below()).getBlock() == Blocks.SMITHING_TABLE && !playerCountdown.containsKey(player)) {
                            // 开始倒计时
                            playerCountdown.put(player, 5);
                            player.sendSystemMessage(net.minecraft.network.chat.Component.literal("倒计时开始！"));
                        }
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            event.getServer().getPlayerList().getPlayers().forEach(player -> {
                // 检查玩家是否有倒计时
                if (playerCountdown.containsKey(player)) {
                    int countdown = playerCountdown.get(player);
                    // 每20个tick（1秒）减少一次倒计时
                    if (player.tickCount % 20 == 0) {
                        countdown--;
                        if (countdown > 0) {
                            playerCountdown.put(player, countdown);
                            // 发送倒计时消息
                            player.sendSystemMessage(net.minecraft.network.chat.Component.literal("倒计时: " + countdown + "秒"));
                        } else {
                            // 倒计时结束，直接传送到上方25格
                            double x = player.getX();
                            double y = player.getY() + 25;
                            double z = player.getZ();
                            player.teleportTo(x, y, z);
                            playerCountdown.remove(player);
                            player.sendSystemMessage(net.minecraft.network.chat.Component.literal("你要起飞喽！"));
                        }
                    }
                } else if (player.level().getBlockState(player.blockPosition().below()).getBlock() == Blocks.SMITHING_TABLE) {
                    // 检查玩家是否开启了飞行模式
                    if (!playerFlightMode.getOrDefault(player, false)) {
                        // 增加计时
                        int time = playerForgeTableTime.getOrDefault(player, 0) + 1;
                        playerForgeTableTime.put(player, time);
                    }
                } else {
                    // 玩家不在锻造台上，重置计时
                    playerForgeTableTime.remove(player);
                }
            });
        }
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        // 检查是否是右键点击锻造台
        if (event.getLevel().getBlockState(event.getPos()).getBlock() == Blocks.SMITHING_TABLE) {
            // 检查玩家是否站在锻造台上
            if (event.getEntity().blockPosition().equals(event.getPos().above())) {
                // 检查玩家是否开启了飞行模式
                if (!playerFlightMode.getOrDefault(event.getEntity(), false)) {
                    // 在玩家正上方生成铁砧
                    if (!event.getLevel().isClientSide()) {
                        event.getLevel().setBlockAndUpdate(event.getEntity().blockPosition().above(5), Blocks.ANVIL.defaultBlockState());
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        // 玩家死亡后重置为默认状态
        playerFlightMode.remove(event.getEntity());
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        // 玩家死亡后重置为默认状态
        playerFlightMode.remove(event.getEntity());
    }
}