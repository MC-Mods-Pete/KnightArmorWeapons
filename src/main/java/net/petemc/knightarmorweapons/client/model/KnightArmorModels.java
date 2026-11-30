package net.petemc.knightarmorweapons.client.model;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;

import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Client-only: the baked Knight armor parts, grouped per armor slot. Every slot has a root with all parts a
 * HumanoidModel needs (head with hat, body, arms, legs); the Knight parts of the slot hang as child "knight" under
 * the matching part. Created once per ArmorRenderer (Fabric ArmorRenderer.Factory).
 */
public final class KnightArmorModels {
    /** Name of the Knight part below the humanoid part it belongs to. */
    private static final String KNIGHT = "knight";
    private static final String[] HUMANOID_PARTS = {"head", "body", "right_arm", "left_arm", "right_leg", "left_leg"};

    private final Map<EquipmentSlot, ModelPart> roots = new EnumMap<>(EquipmentSlot.class);

    public KnightArmorModels(EntityRendererProvider.Context context) {
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            // Every slot bakes its own copy, so no ModelPart is ever shared between two slots
            KnightArmorModel knight = new KnightArmorModel(context.bakeLayer(KnightArmorModel.LAYER_LOCATION));
            Map<String, ModelPart> pieces = new HashMap<>();
            switch (slot) {
                case HEAD -> pieces.put("head", knight.helmet);
                case CHEST -> {
                    pieces.put("body", knight.chestplate);
                    pieces.put("left_arm", knight.left_arm);
                    pieces.put("right_arm", knight.right_arm);
                }
                case LEGS -> {
                    pieces.put("left_leg", knight.leggingsleft);
                    pieces.put("right_leg", knight.leggingsright);
                }
                case FEET -> {
                    pieces.put("left_leg", knight.left_leg);
                    pieces.put("right_leg", knight.right_leg);
                }
                default -> {
                }
            }
            Map<String, ModelPart> parts = new LinkedHashMap<>();
            for (String name : HUMANOID_PARTS) {
                Map<String, ModelPart> children = new LinkedHashMap<>();
                if (name.equals("head")) {
                    children.put("hat", new ModelPart(Collections.emptyList(), Collections.emptyMap()));
                }
                ModelPart piece = pieces.get(name);
                if (piece != null) {
                    // The humanoid part carries the pose, the Knight part sits at its pivot
                    piece.setInitialPose(PartPose.ZERO);
                    piece.resetPose();
                    children.put(KNIGHT, piece);
                }
                parts.put(name, new ModelPart(Collections.emptyList(), children));
            }
            this.roots.put(slot, new ModelPart(Collections.emptyList(), parts));
        }
    }

    /**
     * A model for one submit: takes the pose from the wearer's model when it is rendered (the submit is deferred,
     * so the shared wearer model is posed again for this entity, like Fabric's TransformCopyingModel does).
     */
    public Piece create(EquipmentSlot slot, HumanoidModel<HumanoidRenderState> wearer, boolean babyProportions) {
        return new Piece(this.roots.get(slot), wearer, babyProportions);
    }

    /**
     * A HumanoidModel, so that mods which pose humanoid armor models after setupAnim (e.g. Entity Model Features
     * with animated resource packs) move the Knight armor along with the animated wearer.
     */
    public static final class Piece extends HumanoidModel<HumanoidRenderState> {
        private static final Function<Identifier, RenderType> RENDER_TYPE = RenderTypes::armorCutoutNoCull;

        private final HumanoidModel<HumanoidRenderState> wearer;
        private final boolean babyProportions;

        private Piece(ModelPart root, HumanoidModel<HumanoidRenderState> wearer, boolean babyProportions) {
            super(root, RENDER_TYPE);
            this.wearer = wearer;
            this.babyProportions = babyProportions;
        }

        @Override
        public void setupAnim(HumanoidRenderState state) {
            this.resetPose();
            this.wearer.setupAnim(state);
            copy(this.wearer.head, this.head, 0.75F, 0.75F, 0.75F, 0.0F);
            // Baby body pivot is in the middle of the body, the adult one (and the Knight chestplate) at the top
            copy(this.wearer.body, this.body, 0.5F, 5.0F / 12.0F, 0.5F, -2.5F);
            copy(this.wearer.leftArm, this.leftArm, 0.5F, 5.0F / 12.0F, 0.5F, 0.0F);
            copy(this.wearer.rightArm, this.rightArm, 0.5F, 5.0F / 12.0F, 0.5F, 0.0F);
            copy(this.wearer.leftLeg, this.leftLeg, 0.5F, 4.0F / 12.0F, 0.5F, 0.0F);
            copy(this.wearer.rightLeg, this.rightLeg, 0.5F, 4.0F / 12.0F, 0.5F, 0.0F);
        }

        /**
         * Copies the pose of the wearer's part. Since 26.1 baby humanoids (zombie, husk, drowned, ...) have their own
         * smaller model with different proportions (head 6 instead of 8 pixels, body 4x5 instead of 8x12, ...), so the
         * adult-sized Knight part is scaled to fit (baby scale factors and body offset). The baby adjustment goes on the
         * Knight part, not on the humanoid part, so it stays when another mod replaces the pose of the humanoid part.
         */
        private void copy(ModelPart from, ModelPart to, float babyX, float babyY, float babyZ, float babyOffsetY) {
            to.x = from.x;
            to.y = from.y;
            to.z = from.z;
            to.xRot = from.xRot;
            to.yRot = from.yRot;
            to.zRot = from.zRot;
            to.xScale = from.xScale;
            to.yScale = from.yScale;
            to.zScale = from.zScale;
            to.visible = from.visible;
            if (this.babyProportions && to.hasChild(KNIGHT)) {
                ModelPart knight = to.getChild(KNIGHT);
                knight.xScale = babyX;
                knight.yScale = babyY;
                knight.zScale = babyZ;
                knight.y = babyOffsetY;
            }
        }
    }
}
