<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0"
                xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
    <xsl:output method="html" indent="yes"/>

    <xsl:template match="/recipes/recipe">
        <html>
            <head><title><xsl:value-of select="title"/></title></head>
            <body>
                <h1><xsl:value-of select="title"/></h1>
                <p>Cuisines: <xsl:value-of select="string-join(cuisines/cuisine, ', ')"/></p>
                <p>Difficulty: <xsl:value-of select="difficulty"/></p>
            </body>
        </html>
    </xsl:template>
</xsl:stylesheet>