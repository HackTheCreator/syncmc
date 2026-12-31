package com.syncmc.commands;

import com.syncmc.manager.TPAManager;
import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.Collection;
import java.util.Collections;

public class TPA implements BasicCommand {

    private final Plugin plugin;

    public TPA(Plugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(final CommandSourceStack source, final String[] args) {
        if (!(source.getSender() instanceof Player sender)) {
            source.getSender().sendMessage(Component.text("Apenas jogadores podem usar este comando.", NamedTextColor.RED));
            return;
        }

        if (args.length != 1) {
            Component errorMessage = Component.text("Uso: /tpa <nome de usuário>", NamedTextColor.RED);
            Audience.audience(sender).sendMessage(errorMessage);
            return;
        }

        Player target = Bukkit.getPlayerExact(args[0]);

        if (target != null && target.isOnline()) {
            if (target.getUniqueId().equals(sender.getUniqueId())) {
                Audience.audience(sender).sendMessage(Component.text("Você não pode enviar um pedido de TPA para si mesmo.", NamedTextColor.RED));
                return;
            }

            TPAManager.addToPending(this.plugin, sender.getUniqueId(), target.getUniqueId());

            Component messagePlayerWhoSent = Component.text("Pedido enviado para ", NamedTextColor.GREEN)
                .append(Component.text(target.getName(), NamedTextColor.DARK_GREEN, TextDecoration.BOLD))
                .append(Component.text(" com sucesso! Aguarde o usuário aceitar o seu pedido. O pedido irá expirar em um minuto.", NamedTextColor.GREEN));
            Audience.audience(sender).sendMessage(messagePlayerWhoSent);

            Component acceptButton = Component.text(" [ ACEITAR ]", NamedTextColor.GREEN, TextDecoration.BOLD)
                .clickEvent(ClickEvent.callback(audience -> {
                    // TODO
                }))
                .hoverEvent(HoverEvent.showText(Component.text("Este jogador será teletransportado a sua posição atual.")));

            Component denyButton = Component.text(" [ RECUSAR ]", NamedTextColor.RED, TextDecoration.BOLD)
                .clickEvent(ClickEvent.callback(audience -> {
                    // TODO
                }))
                .hoverEvent(HoverEvent.showText(Component.text("O pedido será rejeitado e o jogador não será teletransportado.")));

            Component messagePlayerWhoReceived = Component.text("Pedido TPA de ", NamedTextColor.AQUA)
                .append(Component.text(sender.getName(), NamedTextColor.DARK_AQUA, TextDecoration.BOLD))
                .append(Component.text(" recebido. Permitir que este jogador se teletransporte a você? O pedido irá expirar em um minuto.", NamedTextColor.AQUA))
                .append(Component.newline())
                .append(acceptButton)
                .append(denyButton);

            Audience.audience(target).sendMessage(messagePlayerWhoReceived);

        } else {
            Component errorMessage = Component.text("O usuário selecionado (" + args[0] + ") não existe ou se desconectou do servidor.", NamedTextColor.RED);
            Audience.audience(sender).sendMessage(errorMessage);
        }
    }

    @Override
    public Collection<String> suggest(final CommandSourceStack source, final String[] args) {
        if (args.length == 0 || args.length == 1) {
            return Bukkit.getOnlinePlayers().stream()
                .map(Player::getName)
                .filter(name -> args.length == 0 || name.toLowerCase().startsWith(args[0].toLowerCase()))
                .toList();
        }

        return Collections.emptyList();
    }

    @Override
    public String permission() {
        return "syncmc.tpa.use";
    }
}
