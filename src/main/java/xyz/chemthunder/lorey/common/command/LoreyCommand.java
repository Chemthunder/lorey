package xyz.chemthunder.lorey.common.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.player.Player;
import xyz.chemthunder.lorey.common.Lorey;
import xyz.chemthunder.lorey.common.util.Roach;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

/**
 * @author Chemthunder
 */
@SuppressWarnings("unused")
public class LoreyCommand {
    public static void load(CommandDispatcher<CommandSourceStack> stack, CommandBuildContext commandBuildContext, Commands.CommandSelection commandSelection) {
        stack.register(literal("lorey").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(literal("roachify")
                        .then(argument("target", EntityArgument.player())
                                .then(argument("mode", StringArgumentType.string())
                                        .suggests((context, builder) -> {
                                            builder.suggest("big_fat_chud");
                                            builder.suggest("short_fuck");
                                            builder.suggest("roach_no_longer");
                                            return builder.buildFuture();
                                        })
                                        .executes(context -> {
                                            Player target = EntityArgument.getPlayer(context, "target");
                                            String mode = StringArgumentType.getString(context, "mode");

                                            Roach outputRoach = switch (mode) {
                                                case "big_fat_chud": {
                                                    yield Roach.LARGE;
                                                }
                                                case "short_fuck": {
                                                    yield Roach.SMALL;
                                                }
                                                default: yield null;
                                            };

                                            if (outputRoach != null) {
                                                if (target.hasAttached(Lorey.ROACH)) {
                                                    Roach roach = target.getAttachedOrThrow(Lorey.ROACH);

                                                    for (Roach.AttributeHolder holder : roach.modifiers) {
                                                        AttributeInstance instance = target.getAttribute(holder.attribute());

                                                        if (instance != null) {
                                                            if (instance.hasModifier(holder.modifier().id())) {
                                                                instance.removeModifier(holder.modifier());
                                                            }
                                                        }
                                                    }
                                                }
                                                target.setAttached(Lorey.ROACH, outputRoach);
                                            } else {
                                                if (target.hasAttached(Lorey.ROACH)) {
                                                    Roach roach = target.getAttachedOrThrow(Lorey.ROACH);

                                                    for (Roach.AttributeHolder holder : roach.modifiers) {
                                                        AttributeInstance instance = target.getAttribute(holder.attribute());

                                                        if (instance != null) {
                                                            if (instance.hasModifier(holder.modifier().id())) {
                                                                instance.removeModifier(holder.modifier());
                                                            }
                                                        }
                                                    }

                                                    target.removeAttached(Lorey.ROACH);
                                                }
                                            }
                                            return Command.SINGLE_SUCCESS;
                                        })
                                )
                        )
                )
        );
    }
}
