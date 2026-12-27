package vegas.tensor.backend.mixins;

import net.minecraft.src.Chunk;
import net.minecraft.src.ChunkCoordIntPair;
import net.minecraft.src.ChunkProvider;
import net.minecraft.src.IChunkProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vegas.tensor.backend.MixinPriority;
import vegas.tensor.backend.events.EventCache;
import vegas.tensor.backend.events.variable.LoadChunkEvent;
import vegas.tensor.misc.imp.Globals;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author Hoosiers
 * @since 09-19-2026
 */

@SuppressWarnings({"unchecked", "rawtypes"})
@Mixin(value = ChunkProvider.class, priority = MixinPriority.VALUE)
public abstract class ChunkProviderMixin implements Globals {

    @Shadow
    private Set droppedChunksSet;

    @Shadow
    private Map chunkMap;

    @Shadow
    protected abstract Chunk worldObj(int chunkX, int chunkY);

    @Shadow
    private IChunkProvider chunkProvider;

    @Shadow
    private Chunk field_28064_b;

    @Shadow
    private List chunkList;

    @Shadow
    public abstract boolean chunkExists(int chunkX, int chunkY);

    @Shadow
    public abstract void populate(IChunkProvider provider, int chunkX, int chunkY);

    @Shadow
    public abstract Chunk provideChunk(int chunkX, int chunkY);

    @Inject(method = "prepareChunk", at = @At("HEAD"), cancellable = true)
    public void tensor_onPrepareChunk(int chunkX, int chunkY, CallbackInfoReturnable<Chunk> cir) {
        if (this.failsNullCheck()) {
            return;
        }

        //This works in singleplayer only, but I need this for easier testing
        if (this.isMultiplayer()) {
            return;
        }

        if (!this.getEventManager().shouldCall(LoadChunkEvent.class)) {
            return;
        }

        int chunkID = ChunkCoordIntPair.chunkXZ2Int(chunkX, chunkY);

        this.droppedChunksSet.remove(chunkID);

        Chunk newChunk = (Chunk) this.chunkMap.get(chunkID);

        if (newChunk == null) {
            newChunk = this.worldObj(chunkX, chunkY);

            if (newChunk == null) {
                if (this.chunkProvider == null) {
                    newChunk = this.field_28064_b;
                } else {
                    newChunk = this.chunkProvider.provideChunk(chunkX, chunkY);
                }
            }

            this.chunkMap.put(chunkID, newChunk);
            this.chunkList.add(newChunk);

            if (newChunk != null) {
                newChunk.func_4143_d();
                newChunk.onChunkLoad();
            }

            if (newChunk != null && !newChunk.isTerrainPopulated && this.chunkExists(chunkX + 1, chunkY + 1) && this.chunkExists(chunkX, chunkY + 1) && this.chunkExists(chunkX + 1, chunkY)) {
                this.populate((IChunkProvider) this, chunkX, chunkY);
            }

            if (this.chunkExists(chunkX - 1, chunkY) && !this.provideChunk(chunkX - 1, chunkY).isTerrainPopulated && this.chunkExists(chunkX - 1, chunkY + 1) && this.chunkExists(chunkX, chunkY + 1) && this.chunkExists(chunkX - 1, chunkY)) {
                this.populate((IChunkProvider) this, chunkX - 1, chunkY);
            }

            if (this.chunkExists(chunkX, chunkY - 1) && !this.provideChunk(chunkX, chunkY - 1).isTerrainPopulated && this.chunkExists(chunkX + 1, chunkY - 1) && this.chunkExists(chunkX, chunkY - 1) && this.chunkExists(chunkX + 1, chunkY)) {
                this.populate((IChunkProvider) this, chunkX, chunkY - 1);
            }

            if (this.chunkExists(chunkX - 1, chunkY - 1) && !this.provideChunk(chunkX - 1, chunkY - 1).isTerrainPopulated && this.chunkExists(chunkX - 1, chunkY - 1) && this.chunkExists(chunkX, chunkY - 1) && this.chunkExists(chunkX - 1, chunkY)) {
                this.populate((IChunkProvider) this, chunkX - 1, chunkY - 1);
            }
        }

        EventCache.getCachedEvent(LoadChunkEvent.class).withVariables(newChunk).call(true);

        cir.setReturnValue(newChunk);
        cir.cancel();
    }
}
