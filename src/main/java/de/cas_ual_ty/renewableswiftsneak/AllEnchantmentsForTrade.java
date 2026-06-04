package de.cas_ual_ty.renewableswiftsneak;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;

import java.util.List;
import java.util.Optional;

@Mod(AllEnchantmentsForTrade.MOD_ID)
public class AllEnchantmentsForTrade
{
    public static final String MOD_ID = "allenchantmentsfortrade";
    
    public AllEnchantmentsForTrade(IEventBus modEventBus, ModContainer modContainer)
    {
        NeoForge.EVENT_BUS.addListener(this::villagerTrades);
    }
    
    private void villagerTrades(VillagerTradesEvent event)
    {
        if(event.getType() == VillagerProfession.LIBRARIAN)
        {
            List<Enchantment> enchantments = event.getRegistryAccess().registry(Registries.ENCHANTMENT).get().stream().toList();

            for(int level : event.getTrades().keySet())
            {
                List<VillagerTrades.ItemListing> trades = event.getTrades().get(level);

                boolean added = false;
                for(int i = 0; i < trades.size(); i++)
                {
                    if(trades.get(i) instanceof VillagerTrades.EnchantBookForEmeralds itemListing)
                    {
                        trades.remove(i);

                        if(!added)
                        {
                            // we replace it
                            trades.add(i, new AllEnchantBooksForEmeralds(itemListing.villagerXp, enchantments));
                        }
                        else
                        {
                            // we removed this one, so next one will be at this index
                            i--;
                        }
                    }
                }
            }
        }
    }
    
    private static class AllEnchantBooksForEmeralds implements VillagerTrades.ItemListing
    {
        private final int villagerXp;
        private List<Enchantment> enchantments;
        
        public AllEnchantBooksForEmeralds(int villagerXp, List<Enchantment> enchantments)
        {
            this.villagerXp = villagerXp;
            this.enchantments = enchantments;
        }
        
        @Override
        public MerchantOffer getOffer(Entity entity, RandomSource randomSource)
        {
            Enchantment enchantment = enchantments.get(randomSource.nextInt(enchantments.size()));
            int level = Mth.nextInt(randomSource, enchantment.getMinLevel(), enchantment.getMaxLevel());
            
            ItemStack itemstack = EnchantedBookItem.createForEnchantment(new EnchantmentInstance(Holder.direct(enchantment), level));
            
            int cost = 2 + randomSource.nextInt(5 + level * 10) + 3 * level;
            
            if(cost > 64)
            {
                cost = 64;
            }
            
            return new MerchantOffer(new ItemCost(Items.EMERALD, cost), Optional.of(new ItemCost(Items.BOOK)), itemstack, 12, villagerXp, 0.2F);
        }
    }
}
