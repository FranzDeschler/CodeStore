import {
    drawSelection,
    EditorView,
    highlightActiveLine,
    highlightActiveLineGutter,
    keymap,
    lineNumbers,
    placeholder
} from "@codemirror/view"
import {Compartment, EditorState} from "@codemirror/state"
import {
    bracketMatching,
    defaultHighlightStyle,
    indentOnInput,
    indentUnit,
    StreamLanguage,
    syntaxHighlighting
} from "@codemirror/language";
import {defaultKeymap, history, historyKeymap, indentWithTab} from "@codemirror/commands";
import {closeBrackets} from "@codemirror/autocomplete";
import {highlightSelectionMatches} from "@codemirror/search";

import {java} from "@codemirror/lang-java";
import {css} from "@codemirror/lang-css";
import {cpp} from "@codemirror/lang-cpp";
import {go} from "@codemirror/lang-go";
import {html} from "@codemirror/lang-html";
import {javascript} from "@codemirror/lang-javascript";
import {php} from "@codemirror/lang-php";
import {python} from "@codemirror/lang-python";
import {xml} from "@codemirror/lang-xml";
import {sql} from "@codemirror/lang-sql";
import {yaml} from "@codemirror/lang-yaml";
import {rust} from "@codemirror/lang-rust";
import {latex} from 'codemirror-lang-latex';
import {csharp} from "@replit/codemirror-lang-csharp";
import {shell} from "@codemirror/legacy-modes/mode/shell"
import {dockerFile} from "@codemirror/legacy-modes/mode/dockerfile"
import {kotlin, objectiveC, scala} from "@codemirror/legacy-modes/mode/clike"
import {octave} from "@codemirror/legacy-modes/mode/octave"
import {mathematica} from "@codemirror/legacy-modes/mode/mathematica"
import {ruby} from "@codemirror/legacy-modes/mode/ruby"
import {perl} from "@codemirror/legacy-modes/mode/perl"
import {groovy} from "@codemirror/legacy-modes/mode/groovy"
import {commonLisp} from "@codemirror/legacy-modes/mode/commonlisp"
import {lua} from "@codemirror/legacy-modes/mode/lua"
import {cobol} from "@codemirror/legacy-modes/mode/cobol"
import {fortran} from "@codemirror/legacy-modes/mode/fortran"
import {swift} from "@codemirror/legacy-modes/mode/swift"

const language = new Compartment();
const readonly = new Compartment();

const state = EditorState.create({
    extensions: [
        lineNumbers(),
        history(),
        indentOnInput(),
        syntaxHighlighting(defaultHighlightStyle, {fallback: true}),
        bracketMatching(),
        closeBrackets(),
        drawSelection(),
        highlightActiveLineGutter(),
        highlightActiveLine(),
        highlightSelectionMatches(),
        keymap.of([
            ...defaultKeymap,
            ...historyKeymap,
            indentWithTab
        ]),
        language.of([]),
        readonly.of(EditorState.readOnly.of(true)),
        indentUnit.of("    "),
        placeholder("Code")
    ]
})

const view = new EditorView({
    state,
    parent: document.body
});

window.editor = {
    setEditable: function(editable) {
        view.dispatch({
            effects: readonly.reconfigure(EditorState.readOnly.of(!editable))
        });
    },

    isEditable: function() {
        return !view.state.readOnly;
    },

    setLanguage: function(languageId) {
        const lang = function() {
            switch(languageId) {
                case "0":
                    return [];
                case "1":
                    return cpp();
                case "2":
                    return StreamLanguage.define(objectiveC);
                case "3":
                    return cpp();
                case "4":
                    return csharp();
                case "5":
                    return StreamLanguage.define(cobol);
                case "6":
                    return StreamLanguage.define(fortran);
                case "7":
                    return html();
                case "8":
                    return css();
                case "9":
                    return javascript();
                case "10":
                    return java();
                case "11":
                    return sql();
                case "12":
                    return StreamLanguage.define(scala);
                case "13":
                    return StreamLanguage.define(lua);
                case "14":
                    return latex();
                case "15":
                    return StreamLanguage.define(commonLisp);
                case "16":
                    return StreamLanguage.define(groovy);
                case "17":
                    return StreamLanguage.define(perl);
                case "18":
                    return python();
                case "19":
                    return php();
                case "20":
                    return StreamLanguage.define(ruby);
                case "21":
                    return yaml();
                case "22":
                    return xml();
                case "23":
                    return StreamLanguage.define(octave);
                case "24":
                    return StreamLanguage.define(mathematica);
                case "25":
                    return StreamLanguage.define(swift);
                case "26":
                    return go();
                case "27":
                    return StreamLanguage.define(shell);
                case "28":
                    return StreamLanguage.define(dockerFile);
                // case "29":
                //     return batch();
                case "30":
                    return javascript({typescript: true});
                case "31":
                    return StreamLanguage.define(kotlin);
                case "32":
                     return rust();
                default:
                    return [];
            }
        }();

        view.dispatch({
            effects: language.reconfigure(lang)
        });
    },

    setContent: function(content) {
        view.dispatch({
            changes: {
                from: 0,
                to: view.state.doc.length,
                insert: content
            }
        });
    },

    getContent: function() {
        return view.state.doc.toString();
    },
};