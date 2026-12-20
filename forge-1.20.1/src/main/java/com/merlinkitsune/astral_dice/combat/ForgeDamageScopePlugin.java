package com.merlinkitsune.astral_dice.combat;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TryCatchBlockNode;
import org.objectweb.asm.tree.VarInsnNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

/** Forge's Mixin runtime has no method wrapper with finally semantics. */
public final class ForgeDamageScopePlugin implements IMixinConfigPlugin {
    private static final String MIXINS = "com.merlinkitsune.astral_dice.mixin.bridge.";
    private static final String SETTLEMENT = "com/merlinkitsune/astral_dice/combat/ForgeMeleeSettlement";
    private static final String FRAME = "L" + SETTLEMENT + "$Hit;";
    private static final String HURT = "(Lnet/minecraft/world/damagesource/DamageSource;F)Z";

    @Override public void onLoad(String mixinPackage) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public boolean shouldApplyMixin(String targetClassName, String mixinClassName) { return true; }
    @Override public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        boolean player = mixinClassName.equals(MIXINS + "PlayerDamageHitMixin");
        if (!player && !mixinClassName.equals(MIXINS + "LivingDamageHitMixin")) return;
        for (MethodNode method : targetClass.methods) {
            if ((method.name.equals("hurt") || method.name.equals("m_6469_")) && method.desc.equals(HURT)) {
                scopeHurt(method, player);
                return;
            }
        }
        throw new IllegalStateException("Missing Forge hurt method in " + targetClassName);
    }

    private static void scopeHurt(MethodNode method, boolean player) {
        int previous = method.maxLocals++;
        var start = new LabelNode();
        var end = new LabelNode();
        var handler = new LabelNode();

        // Keep the previous frame in a method local, including across nested hits.
        var entry = new InsnList();
        entry.add(new VarInsnNode(Opcodes.ALOAD, 0));
        entry.add(new VarInsnNode(Opcodes.ALOAD, 1));
        entry.add(new InsnNode(player ? Opcodes.ICONST_1 : Opcodes.ICONST_0));
        entry.add(new MethodInsnNode(Opcodes.INVOKESTATIC, SETTLEMENT, "enter",
                "(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/damagesource/DamageSource;Z)" + FRAME, false));
        entry.add(new VarInsnNode(Opcodes.ASTORE, previous));
        entry.add(start);
        method.instructions.insert(entry);

        // postApply sees returns inserted by the mixins as well as the original returns.
        for (var instruction : method.instructions.toArray()) {
            if (instruction.getOpcode() == Opcodes.IRETURN) {
                method.instructions.insertBefore(instruction, restore(previous));
            }
        }
        method.instructions.add(end);
        method.instructions.add(handler);
        method.instructions.add(restore(previous));
        method.instructions.add(new InsnNode(Opcodes.ATHROW));
        // Leave any original exception handlers ahead of this finally handler.
        method.tryCatchBlocks.add(new TryCatchBlockNode(start, end, handler, null));
    }

    private static InsnList restore(int previous) {
        var instructions = new InsnList();
        instructions.add(new VarInsnNode(Opcodes.ALOAD, previous));
        instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC, SETTLEMENT, "exit", "(" + FRAME + ")V", false));
        return instructions;
    }
}
