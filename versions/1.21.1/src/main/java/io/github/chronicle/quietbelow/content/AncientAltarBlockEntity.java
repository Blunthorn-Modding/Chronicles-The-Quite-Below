package io.github.chronicle.quietbelow.content;

import io.github.chronicle.quietbelow.QuietBelow;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.math.BlockPos;

import java.util.UUID;

/** Only the placed station identity; no inventory, ticking work or per-sculk entity. */
public final class AncientAltarBlockEntity extends BlockEntity {
    private static final String STATION_ID="chronicle_station_id";
    private UUID stationId=UUID.randomUUID();
    public AncientAltarBlockEntity(BlockPos pos, BlockState state) { super(QuietBelow.ALTAR_BLOCK_ENTITY, pos, state); }
    public UUID stationId(){return stationId;}
    @Override protected void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries){super.writeNbt(nbt,registries);nbt.putString(STATION_ID,stationId.toString());}
    @Override protected void readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries){super.readNbt(nbt,registries);String value=nbt.getString(STATION_ID);try{stationId=UUID.fromString(value);}catch(IllegalArgumentException ignored){stationId=UUID.randomUUID();}}
}
