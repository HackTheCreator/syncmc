package com.syncmc.manager;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class TPAManager {

    public record TPARequest(UUID sender, UUID receiver) {
    }

    private static final List<TPARequest> pending = new ArrayList<>();

    public static void addToPending(Plugin plugin, UUID playerWhoSent, UUID playerWhoReceived) {
        TPARequest request = new TPARequest(playerWhoSent, playerWhoReceived);
        pending.add(request);

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (pending.remove(request)) {
                Player sender = Bukkit.getPlayer(playerWhoSent);
                Player receiver = Bukkit.getPlayer(playerWhoReceived);

                String receiverName = receiver != null ? receiver.getName() : "Jogador";
                String senderName = sender != null ? sender.getName() : "Jogador";

                if (sender != null && sender.isOnline()) {
                    Component msgSender = Component.text("Seu pedido de TPA para ", NamedTextColor.DARK_GRAY)
                            .append(Component.text(receiverName, NamedTextColor.GRAY))
                            .decorate(TextDecoration.BOLD)
                            .append(Component.text(" expirou.", NamedTextColor.DARK_GRAY));

                    Audience.audience(sender).sendMessage(msgSender);
                }

                if (receiver != null && receiver.isOnline()) {
                    Component msgReceiver = Component.text("O pedido de TPA de ", NamedTextColor.DARK_GRAY)
                            .append(Component.text(senderName, NamedTextColor.GRAY))
                            .decorate(TextDecoration.BOLD)
                            .append(Component.text(" expirou.", NamedTextColor.DARK_GRAY));
                    Audience.audience(receiver).sendMessage(msgReceiver);
                }
            }
        }, 20L * 60);
    }

    public static void removeRequest(TPARequest request) {
        pending.remove(request);
    }
}
