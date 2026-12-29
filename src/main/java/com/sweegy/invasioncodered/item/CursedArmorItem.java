package com.sweegy.invasioncodered.item;

//? if <1.21.1 {
import com.google.common.collect.Multimap;
//?} else {

/*import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

import net.neoforged.fml.common.EventBusSubscriber;

import net.neoforged.bus.api.SubscribeEvent;

import net.minecraft.world.item.component.ItemAttributeModifiers;

import net.minecraft.world.entity.EquipmentSlotGroup;

import com.sweegy.invasioncodered.init.CursedArmorMaterial;


*///?}
import com.sweegy.invasioncodered.init.CustomGlintRegistry;
import com.sweegy.invasioncodered.init.InvasioncoderedsweegyportModAttributes;
//? if <1.21.1 {
import com.sweegy.invasioncodered.init.InvasioncoderedsweegyportModSounds;
//?}
import com.sweegy.invasioncodered.interfaces.ICustomGlint;
import com.sweegy.invasioncodered.util.ItemModifierUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
//? if <1.21.1 {
import net.minecraft.world.entity.ai.attributes.Attribute;
//?}
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
//? if <1.21.1 {
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;
//?} else {

/*import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.api.distmarker.Dist;

*///?}

//? if <1.21.1 {
import net.minecraft.world.item.crafting.Ingredient;
//?}
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Entity;
//? if <1.21.1 {
import net.minecraft.sounds.SoundEvent;
//?}
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.Minecraft;

import java.util.function.Consumer;
import java.util.Map;
import java.util.Collections;

import com.sweegy.invasioncodered.init.InvasioncoderedsweegyportModItems;
import com.sweegy.invasioncodered.client.model.unprocessed.ModelgashslitHeadArmor;
import com.sweegy.invasioncodered.client.model.unprocessed.ModelGashslitChestplate;
import com.sweegy.invasioncodered.client.model.unprocessed.ModelGashslitBoots;
import com.sweegy.invasioncodered.client.model.GashslitLeggingsAnimatedModel;

public abstract class CursedArmorItem extends ArmorItem implements ICustomGlint {
	public CursedArmorItem(ArmorItem.Type type, Item.Properties properties) {
		//? if <1.21.1 {
		super(new ArmorMaterial() {
			@Override
			public int getDurabilityForType(ArmorItem.Type type) {
				return new int[]{13, 15, 16, 11}[type.getSlot().getIndex()] * 37;
			}

			@Override
			public int getDefenseForType(ArmorItem.Type type) {
				return new int[]{3, 6, 8, 3}[type.getSlot().getIndex()];
			}

			@Override
			public int getEnchantmentValue() {
				return 9;
			}

			@Override
			public SoundEvent getEquipSound() {
				return InvasioncoderedsweegyportModSounds.CURSED_ARMOR_EQUIP.get();
			}

			@Override
			public Ingredient getRepairIngredient() {
				return Ingredient.of(new ItemStack(InvasioncoderedsweegyportModItems.GASH_INGOT.get()));
			}

			@Override
			public String getName() {
				return "cursed_armor";
			}

			@Override
			public float getToughness() {
				return 3f;
			}

			@Override
			public float getKnockbackResistance() {
				return 0.1f;
			}
		}, type, properties);
		//?} else {
		
		/*super(CursedArmorMaterial.CURSED_ARMOR, type, properties.durability(type.getDurability(37)));
		
		*///?}
	}

    @Override
    public ResourceLocation getCustomGlintTexture(ItemStack stack) {
        return CustomGlintRegistry.RAGE_GLINT;
    }

    @Override
    public Component getName(ItemStack stack) {
        return ((MutableComponent) super.getName(stack)).withStyle(ChatFormatting.RED);
    }

    @Override
    //? if <1.21.1 {
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
        Multimap<Attribute, AttributeModifier> defaultModifiers = super.getDefaultAttributeModifiers(slot);
    //?} else {
    
    /*public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) {
        EquipmentSlot slot = this.type.getSlot();
        return ItemModifierUtils.appendModifier(super.getDefaultAttributeModifiers(stack),
                InvasioncoderedsweegyportModAttributes.GASHSLIT_EQUITMENT_STATE_CHECKER,
                ResourceLocation.fromNamespaceAndPath("invasioncodered", "cursed_armor/" + slot.getName()),
                EquipmentSlotGroup.bySlot(slot), 1.0D, AttributeModifier.Operation.ADD_VALUE);
    }
    
    *///?}

        //? if <1.21.1 {
        if (slot == this.type.getSlot()) {
            return ItemModifierUtils.appendModifier(
                    defaultModifiers,
                    InvasioncoderedsweegyportModAttributes.GASHSLIT_EQUITMENT_STATE_CHECKER.get(),
                    ItemModifierUtils.getUuidForSlot(slot),
                    "Cursed armor state checker",
                    1.0D,
                    AttributeModifier.Operation.ADDITION
            );
        //?} else {
        
    /*protected abstract void registerModel(Consumer<IClientItemExtensions> consumer);

    @EventBusSubscriber(modid = "invasioncodered", value = Dist.CLIENT)
    public static final class ClientModels {
        @SubscribeEvent
        public static void register(RegisterClientExtensionsEvent event) {
            register(event, InvasioncoderedsweegyportModItems.CURSED_ARMOR_HELMET.get());
            register(event, InvasioncoderedsweegyportModItems.CURSED_ARMOR_CHESTPLATE.get());
            register(event, InvasioncoderedsweegyportModItems.CURSED_ARMOR_LEGGINGS.get());
            register(event, InvasioncoderedsweegyportModItems.CURSED_ARMOR_BOOTS.get());
        
        *///?}
        }

        //? if <1.21.1 {
        return defaultModifiers;
        //?} else {
        
        /*private static void register(RegisterClientExtensionsEvent event, Item item) {
            CursedArmorItem armor = (CursedArmorItem) item;
            armor.registerModel(extension -> event.registerItem(extension, item));
        }
        
        *///?}
    }

	public static class Helmet extends CursedArmorItem {
		public Helmet() {
			super(ArmorItem.Type.HELMET, new Item.Properties().fireResistant());
		}

		@Override
		//? if <1.21.1 {
		public void initializeClient(Consumer<IClientItemExtensions> consumer) {
		//?} else {
		
		/*protected void registerModel(Consumer<IClientItemExtensions> consumer) {
		
		*///?}
			consumer.accept(new IClientItemExtensions() {
				private HumanoidModel armorModel = null;

				@Override
				@OnlyIn(Dist.CLIENT)
				public HumanoidModel getHumanoidArmorModel(LivingEntity living, ItemStack stack, EquipmentSlot slot, HumanoidModel defaultModel) {
					if (armorModel == null) {
						armorModel = new HumanoidModel(new ModelPart(Collections.emptyList(),
								Map.of("head", new ModelgashslitHeadArmor(Minecraft.getInstance().getEntityModels().bakeLayer(ModelgashslitHeadArmor.LAYER_LOCATION)).head, "hat", new ModelPart(Collections.emptyList(), Collections.emptyMap()),
										"body", new ModelPart(Collections.emptyList(), Collections.emptyMap()), "right_arm", new ModelPart(Collections.emptyList(), Collections.emptyMap()), "left_arm",
										new ModelPart(Collections.emptyList(), Collections.emptyMap()), "right_leg", new ModelPart(Collections.emptyList(), Collections.emptyMap()), "left_leg",
										new ModelPart(Collections.emptyList(), Collections.emptyMap()))));
					}
					armorModel.crouching = living.isShiftKeyDown();
					armorModel.riding = defaultModel.riding;
					armorModel.young = living.isBaby();
					return armorModel;
				}
			});
		}

		@Override
		//? if <1.21.1 {
		public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
			return "invasioncodered:textures/entities/gashslit_helmet_texture.png";
		//?} else {
		
		/*public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, ArmorMaterial.Layer layer, boolean innerModel) {
			return ResourceLocation.parse("invasioncodered:textures/entities/gashslit_helmet_texture.png");
		
		*///?}
		}
	}

	public static class Chestplate extends CursedArmorItem {
		public Chestplate() {
			super(ArmorItem.Type.CHESTPLATE, new Item.Properties().fireResistant());
		}

		@Override
		//? if <1.21.1 {
		public void initializeClient(Consumer<IClientItemExtensions> consumer) {
		//?} else {
		
		/*protected void registerModel(Consumer<IClientItemExtensions> consumer) {
		
		*///?}
			consumer.accept(new IClientItemExtensions() {
				private HumanoidModel armorModel = null;

				@Override
				@OnlyIn(Dist.CLIENT)
				public HumanoidModel getHumanoidArmorModel(LivingEntity living, ItemStack stack, EquipmentSlot slot, HumanoidModel defaultModel) {
					if (armorModel == null) {
						ModelGashslitChestplate model = new ModelGashslitChestplate(Minecraft.getInstance().getEntityModels().bakeLayer(ModelGashslitChestplate.LAYER_LOCATION));
						armorModel = new HumanoidModel(new ModelPart(Collections.emptyList(),
								Map.of("body", model.Body, "left_arm", model.LeftArm, "right_arm", model.RightArm, "head", new ModelPart(Collections.emptyList(), Collections.emptyMap()), "hat",
										new ModelPart(Collections.emptyList(), Collections.emptyMap()), "right_leg", new ModelPart(Collections.emptyList(), Collections.emptyMap()), "left_leg",
										new ModelPart(Collections.emptyList(), Collections.emptyMap()))));
					}
					armorModel.crouching = living.isShiftKeyDown();
					armorModel.riding = defaultModel.riding;
					armorModel.young = living.isBaby();
					return armorModel;
				}
			});
		}

		@Override
		//? if <1.21.1 {
		public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
			return "invasioncodered:textures/entities/gashslit_armor.png";
		//?} else {
		
		/*public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, ArmorMaterial.Layer layer, boolean innerModel) {
			return ResourceLocation.parse("invasioncodered:textures/entities/gashslit_armor.png");
		
		*///?}
		}
	}

	public static class Leggings extends CursedArmorItem {
		public Leggings() {
			super(ArmorItem.Type.LEGGINGS, new Item.Properties().fireResistant());
		}

		@Override
		//? if <1.21.1 {
		public void initializeClient(Consumer<IClientItemExtensions> consumer) {
		//?} else {
		
		/*protected void registerModel(Consumer<IClientItemExtensions> consumer) {
		
		*///?}
			consumer.accept(new IClientItemExtensions() {
				private GashslitLeggingsAnimatedModel<LivingEntity> armorModel = null;

				@Override
				@OnlyIn(Dist.CLIENT)
				public HumanoidModel getHumanoidArmorModel(LivingEntity living, ItemStack stack, EquipmentSlot slot, HumanoidModel defaultModel) {
					if (armorModel == null) {
						armorModel = new GashslitLeggingsAnimatedModel<>(
								Minecraft.getInstance().getEntityModels().bakeLayer(GashslitLeggingsAnimatedModel.LAYER_LOCATION)
						);
					}
					defaultModel.copyPropertiesTo((HumanoidModel) armorModel);
					//? if <1.21.1 {
					float partialTicks = Minecraft.getInstance().getFrameTime();
					//?} else {
					
					/*float partialTicks = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true);
					
					*///?}
					armorModel.setupCustomAnim(living, partialTicks);
					return armorModel;
				}
			});
		}

		@Override
		//? if <1.21.1 {
		public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
			return "invasioncodered:textures/entities/gashslit_armor.png";
		//?} else {
		
		/*public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, ArmorMaterial.Layer layer, boolean innerModel) {
			return ResourceLocation.parse("invasioncodered:textures/entities/gashslit_armor.png");
		
		*///?}
		}
	}

	public static class Boots extends CursedArmorItem {
		public Boots() {
			super(ArmorItem.Type.BOOTS, new Item.Properties().fireResistant());
		}

		@Override
		//? if <1.21.1 {
		public void initializeClient(Consumer<IClientItemExtensions> consumer) {
		//?} else {
		
		/*protected void registerModel(Consumer<IClientItemExtensions> consumer) {
		
		*///?}
			consumer.accept(new IClientItemExtensions() {
				private HumanoidModel armorModel = null;

				@Override
				@OnlyIn(Dist.CLIENT)
				public HumanoidModel getHumanoidArmorModel(LivingEntity living, ItemStack stack, EquipmentSlot slot, HumanoidModel defaultModel) {
					if (armorModel == null) {
						ModelGashslitBoots model = new ModelGashslitBoots(Minecraft.getInstance().getEntityModels().bakeLayer(ModelGashslitBoots.LAYER_LOCATION));
						armorModel = new HumanoidModel(new ModelPart(Collections.emptyList(),
								Map.of("left_leg", model.LeftLeg, "right_leg", model.RightLeg, "head", new ModelPart(Collections.emptyList(), Collections.emptyMap()), "hat", new ModelPart(Collections.emptyList(), Collections.emptyMap()), "body",
										new ModelPart(Collections.emptyList(), Collections.emptyMap()), "right_arm", new ModelPart(Collections.emptyList(), Collections.emptyMap()), "left_arm",
										new ModelPart(Collections.emptyList(), Collections.emptyMap()))));
					}
					armorModel.crouching = living.isShiftKeyDown();
					armorModel.riding = defaultModel.riding;
					armorModel.young = living.isBaby();
					return armorModel;
				}
			});
		}

		@Override
		//? if <1.21.1 {
		public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
			return "invasioncodered:textures/entities/gashslit_armor.png";
		//?} else {
		
		/*public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, ArmorMaterial.Layer layer, boolean innerModel) {
			return ResourceLocation.parse("invasioncodered:textures/entities/gashslit_armor.png");
		
		*///?}
		}
	}
}
