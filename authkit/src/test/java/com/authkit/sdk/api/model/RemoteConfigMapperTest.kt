package com.authkit.sdk.api.model

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RemoteConfigMapperTest {

    @Test
    fun `parses background media vectors card layout and recursive containers`() {
        val json = JSONObject(
            """
            {
              "projectId": "proj_1",
              "projectName": "Demo",
              "plan": "pro",
              "activeUiPreset": {
                "screens": {
                  "signup": {
                    "enabled": true,
                    "backgroundColor": "#111827",
                    "backgroundType": "image",
                    "backgroundImageUrl": "/assets/hero.png",
                    "backgroundImageScale": "cover",
                    "backgroundVectorPreset": "dots",
                    "backgroundVectorColor": "#38BDF8",
                    "backgroundVectorOpacity": 0.25,
                    "backgroundOverlayColor": "#000000",
                    "backgroundOverlayOpacity": 0.4,
                    "verticalAlign": "bottom",
                    "contentMaxWidth": 420,
                    "cardStyleEnabled": true,
                    "cardBackgroundColor": "#FFFFFF",
                    "cardCornerRadius": 22,
                    "cardPadding": 20,
                    "allowSystemBack": false,
                    "widgets": [
                      {
                        "id": "r1",
                        "type": "row",
                        "mainAxisAlign": "space_between",
                        "children": [
                          {
                            "id": "b1",
                            "type": "back_button",
                            "text": "Back",
                            "action": "go_back",
                            "flexWeight": 1.0
                          },
                          {
                            "id": "t1",
                            "type": "title",
                            "text": "Join Us",
                            "fontFamily": "serif",
                            "fontStyle": "italic",
                            "underline": true,
                            "lineHeight": 1.5
                          }
                        ]
                      }
                    ]
                  }
                }
              }
            }
            """.trimIndent()
        )

        val config = RemoteConfigMapper.parse(json)
        val signup = config.uiPreset!!.screens["signup"]!!

        assertEquals("image", signup.backgroundType)
        assertEquals("/assets/hero.png", signup.backgroundImageUrl)
        assertEquals("dots", signup.backgroundVectorPreset)
        assertEquals(0.4, signup.backgroundOverlayOpacity, 0.001)
        assertEquals("bottom", signup.verticalAlign)
        assertEquals(420, signup.contentMaxWidth)
        assertTrue(signup.cardStyleEnabled)
        assertEquals(22, signup.cardCornerRadius)
        assertFalse(signup.allowSystemBack)

        assertEquals(1, signup.widgets.size)
        val row = signup.widgets[0]
        assertEquals("row", row.type)
        assertEquals("space_between", row.mainAxisAlign)
        assertEquals(2, row.children.size)

        val back = row.children[0]
        assertEquals("back_button", back.type)
        assertEquals("go_back", back.action)
        assertEquals(1.0, back.flexWeight, 0.001)

        val title = row.children[1]
        assertEquals("serif", title.fontFamily)
        assertEquals("italic", title.fontStyle)
        assertTrue(title.underline)
        assertEquals(1.5, title.lineHeight, 0.001)
    }
}
