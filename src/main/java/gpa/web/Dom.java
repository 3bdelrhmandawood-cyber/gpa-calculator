package gpa.web;

import org.teavm.jso.JSBody;
import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;

/** جسر صغير بين Java وعناصر الصفحة. */
final class Dom {
    private Dom() {}

    @JSFunctor
    interface Action extends JSObject {
        void run();
    }

    @JSBody(params = "id", script = "return document.getElementById(id);")
    static native JSObject id(String id);

    @JSBody(params = "tag", script = "return document.createElement(tag);")
    static native JSObject create(String tag);

    @JSBody(params = {"parent", "child"}, script = "parent.appendChild(child);")
    static native void append(JSObject parent, JSObject child);

    @JSBody(params = "el", script = "el.textContent = '';")
    static native void clear(JSObject el);

    @JSBody(params = {"el", "text"}, script = "el.textContent = text;")
    static native void text(JSObject el, String text);

    @JSBody(params = "el", script = "return el.value;")
    static native String value(JSObject el);

    @JSBody(params = {"el", "value"}, script = "el.value = value;")
    static native void setValue(JSObject el, String value);

    @JSBody(params = {"el", "name", "value"}, script = "el.setAttribute(name, value);")
    static native void attr(JSObject el, String name, String value);

    @JSBody(params = {"el", "hidden"}, script = "el.hidden = hidden;")
    static native void hide(JSObject el, boolean hidden);

    @JSBody(params = "el", script = "el.checked = true;")
    static native void check(JSObject el);

    @JSBody(params = "el", script = "el.focus();")
    static native void focus(JSObject el);

    @JSBody(params = {"el", "bad"}, script = "if (bad) el.setAttribute('aria-invalid', 'true'); else el.removeAttribute('aria-invalid');")
    static native void invalid(JSObject el, boolean bad);

    /** preventDefault عشان الفورم مايعملش إعادة تحميل للصفحة. */
    @JSBody(params = {"el", "event", "action"}, script = "el.addEventListener(event, function (e) { if (event === 'submit') e.preventDefault(); action(); });")
    static native void on(JSObject el, String event, Action action);

    /** بيعيد رسم دايرة القلم الأحمر وينزل للنتيجة. */
    @JSBody(params = {"ring", "result"}, script = "ring.classList.remove('go'); void ring.offsetWidth; ring.classList.add('go');"
        + "result.focus({preventScroll: true});"
        + "result.scrollIntoView({block: 'nearest', behavior: matchMedia('(prefers-reduced-motion: reduce)').matches ? 'auto' : 'smooth'});")
    static native void showResult(JSObject ring, JSObject result);

    @JSBody(params = "key", script = "try { return localStorage.getItem(key) || ''; } catch (e) { return ''; }")
    static native String load(String key);

    @JSBody(params = {"key", "value"}, script = "try { localStorage.setItem(key, value); } catch (e) {}")
    static native void store(String key, String value);
}
