package com.c2h6s.etshtinker.init.ItemReg;

import com.c2h6s.etshtinker.Entities.*;
import com.c2h6s.etshtinker.init.etshtinkerTab;
import com.c2h6s.etshtinker.interfaces.IIonizedCannonModule;
import com.c2h6s.etshtinker.tools.item.ionizedCannonModules.BasicBoostModuleItem;
import com.c2h6s.etshtinker.tools.item.ionizedCannonModules.BasicMainModuleItem;
import com.c2h6s.etshtinker.tools.item.ionizedCannonModules.BasicRotateLevelModule;
import com.c2h6s.etshtinker.tools.item.ionizedCannonModules.BasicUniversalModuleItem;
import com.c2h6s.etshtinker.util.Vector2i;
import com.c2h6s.etshtinker.tools.item.ionizedCannonModules.boostModules.AmmoBoostModule;
import com.c2h6s.etshtinker.tools.item.ionizedCannonModules.boostModules.CooldownBoostModule;
import com.c2h6s.etshtinker.tools.item.ionizedCannonModules.boostModules.DamageBoostModule;
import com.c2h6s.etshtinker.tools.item.ionizedCannonModules.boostModules.SonicBoomAutoFireModule;
import com.c2h6s.etshtinker.tools.item.ionizedCannonModules.mainModules.LaserGunMainModule;
import com.c2h6s.etshtinker.tools.item.ionizedCannonModules.mainModules.ScatterBlasterMainModule;
import com.c2h6s.etshtinker.tools.item.ionizedCannonModules.mainModules.SonicBoomMainModule;
import com.c2h6s.etshtinker.tools.item.tinker.ConstrainedPlasmaSaber;
import com.c2h6s.etshtinker.tools.item.tinker.IonizedCannon;
import com.c2h6s.etshtinker.tools.stats.PlasmaGeneratorMaterialStats;
import com.c2h6s.etshtinker.tools.stats.ionizerMaterialStats;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import com.c2h6s.etshtinker.Items.*;
import slimeknights.tconstruct.common.registration.CastItemObject;
import slimeknights.tconstruct.common.registration.ItemDeferredRegisterExtension;
import slimeknights.tconstruct.gadgets.item.ShurikenItem;
import slimeknights.tconstruct.library.tools.item.ModifiableItem;
import com.c2h6s.etshtinker.tools.definition.toolDefinitions;
import slimeknights.tconstruct.library.tools.part.ToolPartItem;

import java.util.List;
import java.util.Map;

import static com.c2h6s.etshtinker.etshtinker.MOD_ID;
import static com.c2h6s.etshtinker.init.etshtinkerTab.TOOLS;


public class etshtinkerItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create( ForgeRegistries.ITEMS, MOD_ID);
    public static final ItemDeferredRegisterExtension CAST = new ItemDeferredRegisterExtension(MOD_ID);
    private static final Item.Properties THROWABLE_PROPS = new Item.Properties().stacksTo(16);
    private static final Item.Properties TOOL =(new Item.Properties().tab(TOOLS).stacksTo(1));
    private static final Item.Properties CASTS =(new Item.Properties().tab(TOOLS));
    private static final Item.Properties PARTS =(new Item.Properties().tab(TOOLS));

    //材料
    public static final RegistryObject<Item> lightless_alloy = ITEMS.register("lightless_alloy",( ) -> new Item(new Item.Properties().tab(etshtinkerTab.MATERIALS)));
    public static final RegistryObject<Item> energized_sculk_alloy = ITEMS.register("energized_sculk_alloy",( ) -> new EnergizedSculkAlloyItem(new Item.Properties().tab(etshtinkerTab.MATERIALS)));
    public static final RegistryObject<Item> lush_mixture = ITEMS.register("lush_mixture",( ) -> new Item(new Item.Properties().tab(etshtinkerTab.MATERIALS)));


    //方块



    //杂项
    public static final RegistryObject<Item> sculk_energycore = ITEMS.register("sculk_energycore", ()->new sculk_energycore(new Item.Properties().stacksTo(64).tab(etshtinkerTab.MIXC)));
    public static final RegistryObject<Item> etshtinker_guide = ITEMS.register("etshtinker_guide", () -> new etshbookitem(new Item.Properties().stacksTo(1).tab(etshtinkerTab.MIXC)));
    public static final RegistryObject<Item> ionized_cannon_prototype = ITEMS.register("ionized_cannon_prototype", ()->new IonizedCannonPrototype(new Item.Properties().stacksTo(1).tab(etshtinkerTab.MIXC)));
    public static final RegistryObject<Item> knsu = ITEMS.register("knsu",( ) -> new Item(new Item.Properties().tab(etshtinkerTab.MIXC)));
    public static final RegistryObject<Item> telson = ITEMS.register("telson",( ) -> new ToolTipedItem(new Item.Properties().tab(etshtinkerTab.MIXC), List.of(Component.translatable("etshtinker.item.tooltip.telson").withStyle(ChatFormatting.YELLOW))));



    //弹射物
    public static final RegistryObject<Item> novasickle = ITEMS.register("novasickle", ()->new ShurikenItem(THROWABLE_PROPS, novasickleEntity::new));
    public static final RegistryObject<Item> exoslash = ITEMS.register("exoslash", ()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> lightningarrow = ITEMS.register("lightningarrow", ()->new lightningarrowitem(new Item.Properties()));
    public static final RegistryObject<Item> shadowaxe = ITEMS.register("shadowaxe", ()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> plasmawaveslash = ITEMS.register("plasmawaveslash", ()->new Item(THROWABLE_PROPS));
    public static final RegistryObject<Item> plasmarrowitem = ITEMS.register("plasmarrowitem", ()->new plasmarrowitem(new Item.Properties()));
    public static final RegistryObject<Item> plasmaexplosion = ITEMS.register("plasmaexplosion", ()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> phantom_sword = ITEMS.register("phantom_sword", ()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> enchantedsword = ITEMS.register("enchantedsword", ()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> night_slash_a = ITEMS.register("night_slash_a", ()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> night_slash_b = ITEMS.register("night_slash_b", ()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> shock_wave = ITEMS.register("shock_wave", ()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> exo_spin = ITEMS.register("exo_spin", ()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> celetus = ITEMS.register("celetus", ()->new Item(new Item.Properties()));



    //工具
    public static final RegistryObject<ModifiableItem> IONIZED_CANNON = ITEMS.register("ionized_cannon", () -> new IonizedCannon(TOOL, toolDefinitions.IONIZED_CANNON));
    public static final RegistryObject<ModifiableItem> constrained_plasma_saber = ITEMS.register("constrained_plasma_saber", () -> new ConstrainedPlasmaSaber(TOOL, toolDefinitions.CONSTRAINED_PLASMA_SABER));





    //部件
    public static final RegistryObject<ToolPartItem> ionizer = ITEMS.register("ionizer", () -> new ToolPartItem(PARTS, ionizerMaterialStats.ID));
    public static final RegistryObject<ToolPartItem> fluid_chamber = ITEMS.register("fluid_chamber", FluidChamberItem::new);
    public static final RegistryObject<ToolPartItem> plasma_generator = ITEMS.register("plasma_generator", () -> new ToolPartItem(PARTS, PlasmaGeneratorMaterialStats.ID));


    public static final RegistryObject<Item> SONIC_BOOM_MODULE = ITEMS.register("sonic_boom_module", () -> new BasicMainModuleItem(new SonicBoomMainModule(),
            List.of(
                    Component.literal("置于模块栏内时：赋予浓缩等离子重炮新的攻击方式").withStyle(ChatFormatting.AQUA),
                    Component.literal("利用声波将等离子聚集至发射方向上的多个点位从而引发剧烈的爆炸，对大范围的敌人造成伤害").withStyle(ChatFormatting.GREEN),
                    Component.literal("离子束发射后会延迟一段时间才爆炸并造成伤害，使用熔融金属或宝石时有25%概率暴击").withStyle(style -> style.withColor(0xB5E61D))
            )));
    public static final RegistryObject<Item> IONIZED_LASER_MODULE = ITEMS.register("laser_module", () -> new BasicMainModuleItem(new LaserGunMainModule(),
            List.of(
                    Component.literal("置于模块栏内时：赋予浓缩等离子重炮新的攻击方式").withStyle(ChatFormatting.AQUA),
                    Component.literal("向等离子注入额外能量从而快速激发出远距离的高能激光").withStyle(ChatFormatting.GREEN),
                    Component.literal("激光能穿透并打击多个目标").withStyle(style -> style.withColor(0xB5E61D))
            )));
    public static final RegistryObject<Item> SCATTER_BLASTER_MODULE = ITEMS.register("scatter_blaster_module", () -> new BasicMainModuleItem(new ScatterBlasterMainModule(),
            List.of(
                    Component.literal("置于模块栏内时：赋予浓缩等离子重炮新的攻击方式").withStyle(ChatFormatting.AQUA),
                    Component.literal("将高温金属化作散弹向敌人倾泻，目标距离越近威力越大。提高射程会略微降低散射角").withStyle(ChatFormatting.GREEN),
                    Component.literal("一次完整蓄力会攻击2次，不使用熔融金属作为弹药会令威力大打折扣").withStyle(style -> style.withColor(0xB5E61D))
            )));

    public static final RegistryObject<Item> AMMO_BOOST_MODULE = ITEMS.register("ammo_boost_module", () -> new BasicBoostModuleItem(new AmmoBoostModule(),
            List.of(
                    Component.literal("置于模块栏内时：强化与其相邻且兼容的主要模块").withStyle(ChatFormatting.AQUA),
                    Component.literal("增加弹仓容量").withStyle(ChatFormatting.GREEN),
                    Component.literal("仅兼容具备多发兼容的主模块").withStyle(ChatFormatting.RED)
            )));
    public static final RegistryObject<Item> DAMAGE_BOOST_MODULE = ITEMS.register("damage_boost_module", () -> new BasicBoostModuleItem(new DamageBoostModule(),
            List.of(
                    Component.literal("置于模块栏内时：强化与其相邻且兼容的主要模块").withStyle(ChatFormatting.AQUA),
                    Component.literal("略微增加伤害倍率").withStyle(ChatFormatting.GREEN),
                    Component.literal("兼容所有主模块").withStyle(ChatFormatting.YELLOW)
            )));
    public static final RegistryObject<Item> COOLDOWN_BOOST_MODULE = ITEMS.register("cooldown_boost_module", () -> new BasicBoostModuleItem(new CooldownBoostModule(),
            List.of(
                    Component.literal("置于模块栏内时：强化与其相邻且兼容的主要模块").withStyle(ChatFormatting.AQUA),
                    Component.literal("略微增加冷却速度").withStyle(ChatFormatting.GREEN),
                    Component.literal("兼容所有主模块").withStyle(ChatFormatting.YELLOW)
            )));
    public static final RegistryObject<Item> SONIC_BOOM_AUTOFIRE_MODULE = ITEMS.register("sonic_boom_autofire_module", () -> new BasicBoostModuleItem(new SonicBoomAutoFireModule(),
            List.of(
                    Component.literal("置于模块栏内时：强化与其相邻且兼容的主要模块").withStyle(ChatFormatting.AQUA),
                    Component.literal("启用自动开火").withStyle(ChatFormatting.GREEN),
                    Component.literal("仅兼容声学震荡激发器模块").withStyle(ChatFormatting.RED)
            )));
    public static final RegistryObject<Item> FORWARD_LEVEL_MODULE = ITEMS.register("forward_level_module", () -> new BasicRotateLevelModule(
            Map.of(new Vector2i(1,0),1,new Vector2i(2,0),1), List.of()));
    public static final RegistryObject<Item> SHIELD_LEVEL_MODULE = ITEMS.register("shield_level_module", () -> new BasicRotateLevelModule(
            Map.of(new Vector2i(1,0),2,new Vector2i(1,-1),1,new Vector2i(1,1),1,new Vector2i(-1,0),-1), List.of()){
        @Override
        public IIonizedCannonModule getModule() {
            return LEVEL_MODULE_UNIQUE;
        }
    });
    public static final RegistryObject<Item> PARALLEL_COOLING_UNIVERSAL_MODULE = ITEMS.register("parallel_cooling_universal_module",()->new BasicUniversalModuleItem(List.of(
            Component.literal("置于模块栏内时：使浓缩等离子重炮获得被动增益").withStyle(ChatFormatting.AQUA),
            Component.literal("使用模块攻击时，缩短其它模块的冷却").withStyle(ChatFormatting.GOLD),
            Component.literal("每增幅等级缩短25%").withStyle(ChatFormatting.YELLOW)
    ),true));
    public static final RegistryObject<Item> SONIC_UNIVERSAL_MODULE = ITEMS.register("sonic_universal_module",()->new BasicUniversalModuleItem(List.of(
            Component.literal("置于模块栏内时：使浓缩等离子重炮获得被动增益").withStyle(ChatFormatting.AQUA),
            Component.literal("将浓缩等离子重炮的伤害类型替换为音爆伤害").withStyle(ChatFormatting.GOLD),
            Component.literal("浓缩等离子重炮不再能触发材料词条").withStyle(ChatFormatting.RED)
    ),true));



    //铸膜
    public static final CastItemObject fluid_chamber_cast = CAST.registerCast("fluid_chamber",new Item.Properties().tab(TOOLS));

    public class configuredMaterial{
        public static final DeferredRegister<Item> ITEMSC = DeferredRegister.create( ForgeRegistries.ITEMS, MOD_ID);
        public static final RegistryObject<Item> exo_alloy = ITEMSC.register("exo_alloy",( ) -> new Item(new Item.Properties().tab(etshtinkerTab.MATERIALS)));//星流合金
    }

}