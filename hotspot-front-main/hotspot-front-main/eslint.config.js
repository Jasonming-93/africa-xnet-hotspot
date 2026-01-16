import js from '@eslint/js'
import pluginVue from 'eslint-plugin-vue'
import pluginCypress from 'eslint-plugin-cypress/flat'
import skipFormatting from '@vue/eslint-config-prettier/skip-formatting'

export default [
  {
    name: 'app/files-to-lint',
    files: ['**/*.{js,mjs,jsx,vue}'],  // Use **/* for recursive matching
  },

  {
    name: 'app/files-to-ignore',
    ignores: ['/dist/', '/dist-ssr/', '/coverage/'],
  },

  js.configs.recommended,
  ...pluginVue.configs['flat/essential'],
  
  {
    ...pluginCypress.configs.recommended,
    files: [
      '_tests_/*.{cy,spec}.{js,ts,jsx,tsx}',  // Fixed file path
      'cypress/e2e/*.{cy,spec}.{js,ts,jsx,tsx}',  // Fixed file path
      'cypress/support/*.{js,ts,jsx,tsx}',  // Fixed file path
    ],
  },
  
  skipFormatting,  // Assuming this is correctly intended
]
