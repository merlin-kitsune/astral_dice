package com.merlinkitsune.astral_dice.mixin.trade;

import com.merlinkitsune.astral_dice.trade.EmeraldDiceTrade;
import net.minecraft.world.inventory.MerchantContainer;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffers;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 在报价匹配(updateSellItem)时开启绿宝石骰子交易上下文。 */
@Mixin(MerchantContainer.class)
public abstract class MerchantContainerMixin {

    @Shadow @Final private Merchant merchant;

    @Inject(method = "updateSellItem", at = @At("HEAD"))
    private void astralDice$beginSwap(CallbackInfo ci) {
        if (this.merchant != null) {
            EmeraldDiceTrade.begin(this.merchant.getTradingPlayer());
        }
    }

    @Inject(method = "updateSellItem", at = @At("RETURN"))
    private void astralDice$endSwap(CallbackInfo ci) {
        EmeraldDiceTrade.end();
    }

    /**
     * 报价匹配也要看到**过滤后**的列表：`updateSellItem` 用 `merchant.getOffers()` 调
     * `getRecipeFor(槽位A, 槽位B, selectionHint)`，而 selectionHint 是客户端菜单里的索引 ——
     * 列表顺序一旦与服务端不同，就会「放对了材料却匹配到另一条报价」。
     *
     * <p>改为在局部变量写入处使用 {@code @ModifyVariable(at = @At("STORE"), ordinal = 0)}，
     * 避免与其他模组的 {@code @Redirect} 冲突。
     */
    @ModifyVariable(method = "updateSellItem", at = @At("STORE"), ordinal = 0)
    private MerchantOffers astralDice$filterEmeraldExchange(MerchantOffers offers) {
        if (this.merchant == null || offers == null) return offers;
        MerchantOffers filtered = EmeraldDiceTrade.filteredFor(this.merchant.getTradingPlayer(), offers);
        return filtered != null ? filtered : offers;
    }
}
