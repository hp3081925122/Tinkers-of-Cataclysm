package org.hp.tinkers_of_cataclysm;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraft.resources.ResourceLocation;
import com.github.L_Ender.cataclysm.init.ModTag;
import org.hp.hpslib.tinkers.structure.StructureEyeRegistry;
import org.hp.tinkers_of_cataclysm.modifier.CursiumBowModifier;
import org.hp.tinkers_of_cataclysm.modifier.CursiumArmorModifier;
import org.hp.tinkers_of_cataclysm.modifier.AbyssBlastModifier;
import org.hp.tinkers_of_cataclysm.modifier.AbyssalSacrificeModifier;
import org.hp.tinkers_of_cataclysm.modifier.AncientMetalArmorModifier;
import org.hp.tinkers_of_cataclysm.modifier.AncientSpearModifier;
import org.hp.tinkers_of_cataclysm.modifier.BlackSteelModifier;
import org.hp.tinkers_of_cataclysm.modifier.IgnitiumArmorMarkerModifier;
import org.hp.tinkers_of_cataclysm.modifier.IgnitiumHelmetModifier;
import org.hp.tinkers_of_cataclysm.modifier.IncineratorModifier;
import org.hp.tinkers_of_cataclysm.modifier.KoboletonBoneModifier;
import org.hp.tinkers_of_cataclysm.modifier.LacrimaModifier;
import org.hp.tinkers_of_cataclysm.modifier.MonstrousHelmModifier;
import org.hp.tinkers_of_cataclysm.modifier.RemnantSkullModifier;
import org.hp.tinkers_of_cataclysm.modifier.RageModifier;
import org.hp.tinkers_of_cataclysm.modifier.StormEssenceModifier;
import org.hp.tinkers_of_cataclysm.modifier.TidalSplitModifier;
import org.hp.tinkers_of_cataclysm.modifier.VoidRuneModifier;
import org.hp.tinkers_of_cataclysm.modifier.WitheriteArmorModifier;
import org.hp.tinkers_of_cataclysm.modifier.WrathOfDesertModifier;
import org.hp.tinkers_of_cataclysm.network.CursiumNetwork;
import org.hp.tinkers_of_cataclysm.modifier.VoidJawModifier;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.modifiers.ModifierManager;

/** 灾变匠魂兼容附属模组入口。 */
@Mod(Tinkers_of_cataclysm.MODID)
public class Tinkers_of_cataclysm {

    /** 模组命名空间。 */
    public static final String MODID = "tinkers_of_cataclysm";
    /** 腾炎头盔部件的熔岩明视与炽热烙印词条。 */
    public static final ModifierId IGNITIUM_HELMET_MODIFIER = new ModifierId(MODID, "ignitium_helmet");
    /** 腾炎护腿部件的标记词条。 */
    public static final ModifierId IGNITIUM_LEGGINGS_MODIFIER = new ModifierId(MODID, "ignitium_leggings");
    /** 腾炎靴子部件的标记词条。 */
    public static final ModifierId IGNITIUM_BOOTS_MODIFIER = new ModifierId(MODID, "ignitium_boots");
    /** 灾变材料顶端部件的烈焰轰击词条。 */
    public static final ModifierId INCINERATOR_MODIFIER = new ModifierId(MODID, "incinerator");
    /** 咒魂头盔部件的幽灵视觉词条。 */
    public static final ModifierId CURSIUM_HELMET_MODIFIER = new ModifierId(MODID, "cursium_helmet");
    /** 咒魂胸甲部件的不死复生词条。 */
    public static final ModifierId CURSIUM_CHESTPLATE_MODIFIER = new ModifierId(MODID, "cursium_chestplate");
    /** 咒魂护腿部件的魂灵闪避词条。 */
    public static final ModifierId CURSIUM_LEGGINGS_MODIFIER = new ModifierId(MODID, "cursium_leggings");
    /** 咒魂靴子部件的鬼魅之足词条。 */
    public static final ModifierId CURSIUM_BOOTS_MODIFIER = new ModifierId(MODID, "cursium_boots");
    /** 咒魂弓把和弓臂的幽灵箭矢词条。 */
    public static final ModifierId CURSIUM_BOW_MODIFIER = new ModifierId(MODID, "cursium_bow");
    /** 灾变材料顶端部件的怒气词条。 */
    public static final ModifierId RAGE_MODIFIER = new ModifierId(MODID, "rage");
    /** 泪宝石近战升级的雷霆词条。 */
    public static final ModifierId LACRIMA_MODIFIER = new ModifierId(MODID, "lacrima");
    /** 风暴精华投掷命中的雷暴强化。 */
    public static final ModifierId STORM_ESSENCE_MODIFIER = new ModifierId(MODID, "storm_essence");
    /** 恶兽犄角头盔部件的低生命值反击词条。 */
    public static final ModifierId MONSTROUS_HELM_MODIFIER = new ModifierId(MODID, "monstrous_helm");
    /** 虚空之颚箭头材料的虚空散射词条。 */
    public static final ModifierId VOID_SCATTER_ARROW_MODIFIER = new ModifierId(MODID, "void_scatter_arrow");
    /** 虚空核心能力强化的虚空符文词条。 */
    public static final ModifierId VOID_RUNE_MODIFIER = new ModifierId(MODID, "void_rune");
    /** 遗魂粘液头颅的随机移动头颅特性。 */
    public static final ModifierId REMNANT_SKULL_MODIFIER = new ModifierId(MODID, "remnant_skull");
    /** 深渊之卵能力强化的深渊冲击波词条。 */
    public static final ModifierId ABYSS_BLAST_MODIFIER = new ModifierId(MODID, "abyss_blast");
    /** 深渊祭品伤害升级的深渊诅咒词条。 */
    public static final ModifierId ABYSSAL_SACRIFICE_MODIFIER = new ModifierId(MODID, "abyssal_sacrifice");
    /** 凋零合金盔甲的先驱者火力词条。 */
    public static final ModifierId WITHERITE_ARMOR_MODIFIER = new ModifierId(MODID, "witherite_armor");
    /** 骸龙之骨顶端部件的缴械词条。 */
    public static final ModifierId KOBOLETON_BONE_MODIFIER = new ModifierId(MODID, "koboleton_bone");
    /** 远古金属顶端部件的远古沙尘暴词条。 */
    public static final ModifierId ANCIENT_SPEAR_MODIFIER = new ModifierId(MODID, "ancient_spear");
    /** 远古金属弓把和弓臂的诅咒沙暴词条。 */
    public static final ModifierId WRATH_OF_DESERT_MODIFIER = new ModifierId(MODID, "wrath_of_the_desert");
    /** 远古金属盔甲部件的沙漠诅咒免疫词条。 */
    public static final ModifierId ANCIENT_METAL_ARMOR_MODIFIER = new ModifierId(MODID, "ancient_metal_armor");
    /** 黑钢部件触发殆灭战锤终结效果的词条。 */
    public static final ModifierId BLACK_STEEL_MODIFIER = new ModifierId(MODID, "black_steel");
    public static final ModifierId TIDAL_SPLIT_MODIFIER = new ModifierId(MODID, "tidal_split");

    /** 注册本附属模组需要的静态匠魂词条。 */
    public Tinkers_of_cataclysm() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        // 注册灾变金属的独立熔融流体，供匠魂熔炼炉和浇注配方使用。
        MoltenFluids.register(modEventBus);
        GatlingItems.register(modEventBus);
        TidalClawsItems.register(modEventBus);
        IncineratorItems.register(modEventBus);
        modEventBus.addListener(this::registerModifiers);
        // 将灾变的定位眼睛和结构标签加入 HPSlib 的通用注册表。
        StructureEyeRegistry.register(new ResourceLocation("cataclysm", "mech_eye"), ModTag.EYE_OF_MECH_LOCATED,
                "structure_eye.tinkers_of_cataclysm.target.mech_eye");
        StructureEyeRegistry.register(new ResourceLocation("cataclysm", "flame_eye"), ModTag.EYE_OF_FLAME_LOCATED,
                "structure_eye.tinkers_of_cataclysm.target.flame_eye");
        StructureEyeRegistry.register(new ResourceLocation("cataclysm", "void_eye"), ModTag.EYE_OF_RUINED_LOCATED,
                "structure_eye.tinkers_of_cataclysm.target.void_eye");
        StructureEyeRegistry.register(new ResourceLocation("cataclysm", "monstrous_eye"), ModTag.EYE_OF_MONSTROUS_LOCATED,
                "structure_eye.tinkers_of_cataclysm.target.monstrous_eye");
        StructureEyeRegistry.register(new ResourceLocation("cataclysm", "abyss_eye"), ModTag.EYE_OF_ABYSS_LOCATED,
                "structure_eye.tinkers_of_cataclysm.target.abyss_eye");
        StructureEyeRegistry.register(new ResourceLocation("cataclysm", "desert_eye"), ModTag.EYE_OF_DESERT_LOCATED,
                "structure_eye.tinkers_of_cataclysm.target.desert_eye");
        StructureEyeRegistry.register(new ResourceLocation("cataclysm", "cursed_eye"), ModTag.EYE_OF_CURSE_LOCATED,
                "structure_eye.tinkers_of_cataclysm.target.cursed_eye");
        StructureEyeRegistry.register(new ResourceLocation("cataclysm", "storm_eye"), ModTag.EYE_OF_STORM_LOCATED,
                "structure_eye.tinkers_of_cataclysm.target.storm_eye");
        CursiumNetwork.register();
    }

    /** 将材料 JSON 引用的静态词条加入匠魂词条管理器。 */
    private void registerModifiers(ModifierManager.ModifierRegistrationEvent event) {
        event.registerStatic(IGNITIUM_HELMET_MODIFIER, new IgnitiumHelmetModifier());
        event.registerStatic(IGNITIUM_LEGGINGS_MODIFIER, new IgnitiumArmorMarkerModifier());
        event.registerStatic(IGNITIUM_BOOTS_MODIFIER, new IgnitiumArmorMarkerModifier());
        event.registerStatic(INCINERATOR_MODIFIER, new IncineratorModifier());
        event.registerStatic(CURSIUM_HELMET_MODIFIER, new CursiumArmorModifier());
        event.registerStatic(CURSIUM_CHESTPLATE_MODIFIER, new CursiumArmorModifier());
        event.registerStatic(CURSIUM_LEGGINGS_MODIFIER, new CursiumArmorModifier());
        event.registerStatic(CURSIUM_BOOTS_MODIFIER, new CursiumArmorModifier());
        event.registerStatic(CURSIUM_BOW_MODIFIER, new CursiumBowModifier());
        event.registerStatic(RAGE_MODIFIER, new RageModifier());
        event.registerStatic(LACRIMA_MODIFIER, new LacrimaModifier());
        event.registerStatic(STORM_ESSENCE_MODIFIER, new StormEssenceModifier());
        event.registerStatic(MONSTROUS_HELM_MODIFIER, new MonstrousHelmModifier());
        event.registerStatic(VOID_SCATTER_ARROW_MODIFIER, new VoidJawModifier());
        event.registerStatic(VOID_RUNE_MODIFIER, new VoidRuneModifier());
        event.registerStatic(REMNANT_SKULL_MODIFIER, new RemnantSkullModifier());
        event.registerStatic(ABYSS_BLAST_MODIFIER, new AbyssBlastModifier());
        event.registerStatic(ABYSSAL_SACRIFICE_MODIFIER, new AbyssalSacrificeModifier());
        event.registerStatic(WITHERITE_ARMOR_MODIFIER, new WitheriteArmorModifier());
        event.registerStatic(KOBOLETON_BONE_MODIFIER, new KoboletonBoneModifier());
        event.registerStatic(ANCIENT_SPEAR_MODIFIER, new AncientSpearModifier());
        event.registerStatic(WRATH_OF_DESERT_MODIFIER, new WrathOfDesertModifier());
        event.registerStatic(ANCIENT_METAL_ARMOR_MODIFIER, new AncientMetalArmorModifier());
        event.registerStatic(BLACK_STEEL_MODIFIER, new BlackSteelModifier());
        event.registerStatic(TIDAL_SPLIT_MODIFIER, new TidalSplitModifier());
    }
}
