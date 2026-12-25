package xyz.chemthunder.lorey.common.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import xyz.chemthunder.lorey.common.Lorey;

import java.util.List;

import static xyz.chemthunder.lorey.common.Lorey.id;

/**
 * @author Chemthunder
 */
@SuppressWarnings("ClassCanBeRecord")
public class Roach {
    public static final Codec<Roach> CODEC;
    public static final StreamCodec<ByteBuf, Roach> STREAM_CODEC;

    public static final Roach SMALL;
    public static final Roach LARGE;

    public final List<AttributeHolder> modifiers;
    public final double hungerConsumption;

    public Roach(List<AttributeHolder> modifiers, double hungerConsumption) {
        this.modifiers = modifiers;
        this.hungerConsumption = hungerConsumption;
    }

    public static void tickAttributes(Player player) {
        if (player.hasAttached(Lorey.ROACH)) {
            Roach roach = player.getAttachedOrThrow(Lorey.ROACH);

            for (AttributeHolder holder : roach.modifiers) {
                AttributeInstance instance = player.getAttribute(holder.attribute());

                if (instance != null) {
                    instance.addOrUpdateTransientModifier(holder.modifier());
                }
            }
        }
    }

    public static void tick(Player player) {
        Roach roach = player.getAttachedOrThrow(Lorey.ROACH);

        Vec3 pullPos = player.position().add(0, 0.75, 0);

        if (player.getAttachedOrElse(Lorey.IS_HOLDING, false) && player.hasAttached(Lorey.CLIMB_POS)) {
            Vec3 vec3 = player.getAttachedOrElse(Lorey.CLIMB_POS, Vec3.ZERO);

            Vec3 velocity = vec3.subtract(pullPos).normalize().reverse().scale(-0.22);

            if (pullPos != vec3) {
                player.addDeltaMovement(velocity);

                if (player.tickCount % 10 == 0) {
                    player.getFoodData().addExhaustion((float) roach.hungerConsumption);
                }
            }
        }
    }

    static {
        CODEC = RecordCodecBuilder.create(codec -> codec.group(
                AttributeHolder.CODEC.listOf().fieldOf("modifiers").forGetter(roach -> roach.modifiers),
                Codec.DOUBLE.fieldOf("hunger_consumption").forGetter(roach -> roach.hungerConsumption)
        ).apply(codec, Roach::new));

        STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

        SMALL = new Roach(
                List.of(
                        new AttributeHolder(
                                Attributes.MOVEMENT_SPEED,
                                new AttributeModifier(
                                        id("small_speed"),
                                        0.05,
                                        AttributeModifier.Operation.ADD_VALUE
                                )
                        ),
                        new AttributeHolder(
                                Attributes.MAX_HEALTH,
                                new AttributeModifier(
                                        id("small_less_health"),
                                        -2.0,
                                        AttributeModifier.Operation.ADD_VALUE
                                )
                        ),
                        new AttributeHolder(
                                Attributes.SCALE,
                                new AttributeModifier(
                                        id("short_ass_fuck"),
                                        -0.50,
                                        AttributeModifier.Operation.ADD_VALUE
                                )
                        ),
                        new AttributeHolder(
                                Attributes.ATTACK_DAMAGE,
                                new AttributeModifier(
                                        id("short_dama"),
                                        -0.8,
                                        AttributeModifier.Operation.ADD_VALUE
                                )
                        )
                ),
                1.0
        );

        LARGE = new Roach(
                List.of(
                        new AttributeHolder(
                                Attributes.ARMOR,
                                new AttributeModifier(
                                        id("large_armor"),
                                        2.0,
                                        AttributeModifier.Operation.ADD_VALUE
                                )
                        ),
                        new AttributeHolder(
                                Attributes.SCALE,
                                new AttributeModifier(
                                        id("large_size"),
                                        0.5,
                                        AttributeModifier.Operation.ADD_VALUE
                                )
                        ),
                        new AttributeHolder(
                                Attributes.MAX_HEALTH,
                                new AttributeModifier(
                                        id("large_more_health"),
                                        2.0,
                                        AttributeModifier.Operation.ADD_VALUE
                                )
                        )
                ),
                2.0
        );
    }

    public record AttributeHolder(Holder<Attribute> attribute, AttributeModifier modifier) {
        public static final Codec<AttributeHolder> CODEC = RecordCodecBuilder.create(codec -> codec.group(
                BuiltInRegistries.ATTRIBUTE.holderByNameCodec().fieldOf("attribute").forGetter(AttributeHolder::attribute),
                AttributeModifier.CODEC.fieldOf("modifier").forGetter(AttributeHolder::modifier)
        ).apply(codec, AttributeHolder::new));
    }
}