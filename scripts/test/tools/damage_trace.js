// AutoJS server side, in an isolated test world. Call damageTrace(this, "start" / "read" / "stop").
// Every hook returns PASS. No player names, UUIDs, inventory data or file I/O.
function damageTrace(scope, action) {
    var key = "__astralDiceDamageTrace";
    var state = scope[key];
    if (action === "read") {
        if (!state) throw Error("No active trace");
        return state.rows.slice();
    }
    if (action !== "start" && action !== "stop") throw Error("Unknown trace action");
    if (state) {
        state.handles.forEach(function (handle) { handle.unregister(); });
        delete scope[key];
    }
    if (action === "stop") return state ? state.rows : [];

    var load = function (name) { return Java.loadClass(name); };
    var api = "com.merlinkitsune.starengine.api.";
    var hooks = load(api + "combat.damage.DamageHooks");
    var hook = load(api + "combat.damage.DamageHook");
    var phases = load(api + "combat.damage.DamagePhase");
    var pass = load(api + "event.core.EventResult").PASS;
    var rules = load("com.merlinkitsune.astral_dice.damage.DamageRuleRegistry");
    var version = String(AutoJS.modVersion("minecraft"));
    var srg = version === "1.20.1" && typeof AutoJS.server().getPlayerList !== "function";
    function id(entity) {
        return entity == null ? null : Number(srg ? entity.m_19879_() : entity.getId());
    }
    function sourceId(source) {
        var opt = srg ? source.m_269150_().m_203543_() : source.typeHolder().unwrapKey();
        if (!opt.isPresent()) return null;
        var type = opt.get();
        return String(srg ? type.m_135782_() : version === "26.1.2" ? type.identifier() : type.location());
    }
    state = {rows: [], handles: []};
    scope[key] = state;
    var observer = new JavaAdapter(hook, {onDamage: function (ctx) {
        if (state.rows.length >= 512) return pass;
        try {
            var target = ctx.entity(), source = ctx.source();
            var level = srg ? target.m_9236_() : target.level();
            state.rows.push({
                tick: Number(srg ? level.m_46467_() : level.getGameTime()),
                target: id(target), phase: String(ctx.phase()), source: sourceId(source),
                attacker: id(srg ? source.m_7639_() : source.getEntity()),
                direct: id(srg ? source.m_7640_() : source.getDirectEntity()),
                original: Number(ctx.originalAmount()), amount: Number(ctx.amount()),
                health: Number(srg ? target.m_21223_() : target.getHealth()),
                absorption: Number(srg ? target.m_6103_() : target.getAbsorptionAmount()),
                category: String(rules.hitCategory(source, target)),
                skipAttributes: rules.skipsApothicAttributes(source), canceled: ctx.isCanceled()
            });
        } catch (error) {
            state.rows.push({error: String(error)});
        }
        return pass;
    }});
    try {
        [phases.INCOMING, phases.AFTER_ARMOR, phases.POST].forEach(function (phase) {
            state.handles.push(hooks.register(phase, -999, observer));
        });
    } catch (error) {
        damageTrace(scope, "stop");
        throw error;
    }
    return state.handles.length;
}
