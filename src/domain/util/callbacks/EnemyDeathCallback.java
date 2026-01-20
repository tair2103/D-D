package domain.util.callbacks;

import domain.unit.enemy.Enemy;

public interface EnemyDeathCallback {
    void OnEnemyDeath (Enemy enemy, boolean fromMeleeCombat);
}
