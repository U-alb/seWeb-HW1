<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0"
                xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
    <xsl:output method="html" indent="yes" omit-xml-declaration="yes"/>

    <xsl:param name="userSkill" select="''"/>

    <xsl:template match="/recipes">
        <html>
            <head>
                <title>Recipes (XSLT)</title>
                <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css"/>
                <link rel="stylesheet" href="/css/custom.css"/>
                <style>
                    tr.bg-match td { background-color: #fff3cd !important; }
                    tr.bg-other td { background-color: #d4edda !important; }
                </style>
            </head>
            <body>
                <div class="container mt-4">
                    <h1>All Recipes (XSLT Rendered)</h1>
                    <a href="/" class="btn btn-secondary mb-3">← Back</a>
                    <table class="table table-bordered">
                        <thead>
                            <tr>
                                <th>ID</th>
                                <th>Title</th>
                                <th>Cuisines</th>
                                <th>Difficulty</th>
                                <th>Action</th>
                            </tr>
                        </thead>
                        <tbody>
                            <xsl:for-each select="recipe">
                                <xsl:variable name="difficulty" select="normalize-space(difficulty)"/>
                                <tr>
                                    <xsl:attribute name="class">
                                        <xsl:choose>
                                            <xsl:when test="$difficulty = $userSkill">bg-match</xsl:when>
                                            <xsl:otherwise>bg-other</xsl:otherwise>
                                        </xsl:choose>
                                    </xsl:attribute>
                                    <td><xsl:value-of select="@id"/></td>
                                    <td><xsl:value-of select="title"/></td>
                                    <td>
                                        <xsl:for-each select="cuisines/cuisine">
                                            <xsl:value-of select="."/>
                                            <xsl:if test="position() != last()">, </xsl:if>
                                        </xsl:for-each>
                                    </td>
                                    <td><xsl:value-of select="difficulty"/></td>
                                    <td>
                                        <a href="/recipe/{@id}" class="btn btn-sm btn-primary">Details</a>
                                    </td>
                                </tr>
                            </xsl:for-each>
                        </tbody>
                    </table>
                </div>
            </body>
        </html>
    </xsl:template>
</xsl:stylesheet>