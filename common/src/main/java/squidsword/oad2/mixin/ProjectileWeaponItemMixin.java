package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import squidsword.oad2.research.ResearchUpgrade;

@Mixin(ProjectileWeaponItem.class)
public abstract class ProjectileWeaponItemMixin {

    private static final double MARKSMAN_DAMAGE = 1.3;

    /** Marksman: with an Aetherite sword or axe holstered, bow and crossbow arrows hit harder. */
    @ModifyReturnValue(method = "createProjectile", at = @At("RETURN"))
    private Projectile oad2$marksman(Projectile projectile, Level level, LivingEntity shooter, ItemStack weapon, ItemStack ammo, boolean isCrit) {
        if (projectile instanceof AbstractArrow arrow && shooter instanceof Player player && ResearchUpgrade.MARKSMAN.isActive(player)) {
            arrow.setBaseDamage(((AbstractArrowAccessor) arrow).oad2$getBaseDamage() * MARKSMAN_DAMAGE);
        }
        return projectile;
    }
}
