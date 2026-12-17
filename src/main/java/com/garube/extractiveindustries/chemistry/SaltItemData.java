package com.garube.extractiveindustries.chemistry;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.Locale;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.Nullable;

/**
 * Immutable data component payload identifying a generated {@link PotentialSalt} stored on
 * {@link ChemicalSaltItem} stacks.
 */
public record SaltItemData(String saltId) {
    public static final SaltItemData EMPTY = new SaltItemData("");

    public static final Codec<SaltItemData> CODEC = Codec.STRING.xmap(SaltItemData::of, SaltItemData::saltId);

    public static final StreamCodec<ByteBuf, SaltItemData> STREAM_CODEC =
            ByteBufCodecs.STRING_UTF8.map(SaltItemData::of, SaltItemData::saltId);

    public SaltItemData {
        saltId = saltId == null ? "" : saltId.trim().toLowerCase(Locale.ROOT);
    }

    public static SaltItemData of(String saltId) {
        if (saltId == null || saltId.isBlank()) {
            return EMPTY;
        }
        PotentialSalt resolved = SaltCatalog.resolve(saltId);
        return new SaltItemData(resolved != null ? resolved.id() : saltId.trim().toLowerCase(Locale.ROOT));
    }

    public static SaltItemData of(PotentialSalt salt) {
        return salt == null ? EMPTY : new SaltItemData(salt.id());
    }

    public boolean isEmpty() {
        return saltId.isEmpty();
    }

    public @Nullable PotentialSalt resolve() {
        return isEmpty() ? null : SaltCatalog.resolve(saltId);
    }

    public int getTintColor() {
        PotentialSalt resolved = resolve();
        return resolved != null ? (0xFF000000 | resolved.rgb()) : 0xFFFFFFFF;
    }
}
