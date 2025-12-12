/**
 * @author Rich Tibbett / https://github.com/richtr
 * @author Don McCurdy / https://www.donmccurdy.com
 * @author Takahiro / https://github.com/takahirox
 */

( function () {

    class GLTFLoader extends THREE.Loader {

        constructor( manager ) {

            super( manager );

            this.dracoLoader = null;
            this.ktx2Loader = null;
            this.meshoptDecoder = null;

            this.pluginCallbacks = [];

            this.register( function ( parser ) {

                return new GLTFMaterialsClearcoatExtension( parser );

            } );

            this.register( function ( parser ) {

                return new GLTFTextureBasisUExtension( parser );

            } );

            this.register( function ( parser ) {

                return new GLTFTextureWebPExtension( parser );

            } );

            this.register( function ( parser ) {

                return new GLTFMaterialsTransmissionExtension( parser );

            } );

            this.register( function ( parser ) {

                return new GLTFMaterialsVolumeExtension( parser );

            } );

            this.register( function ( parser ) {

                return new GLTFMaterialsIorExtension( parser );

            } );

            this.register( function ( parser ) {

                return new GLTFMaterialsSpecularExtension( parser );

            } );

            this.register( function ( parser ) {

                return new GLTFLightsExtension( parser );

            } );

            this.register( function ( parser ) {

                return new GLTFMeshoptCompression( parser );

            } );

        }

        load( url, onLoad, onProgress, onError ) {

            const scope = this;

            let resourcePath;

            if ( this.resourcePath !== '' ) {

                resourcePath = this.resourcePath;

            } else if ( this.path !== '' ) {

                resourcePath = this.path;

            } else {

                resourcePath = THREE.LoaderUtils.extractUrlBase( url );

            }

            // Tells the LoadingManager to track an extra item, which resolves after
            // the model is fully loaded. This means the count of items loaded will
            // be incorrect, but ensures manager.onLoad() does not fire early.
            this.manager.itemStart( url );

            const _onError = function ( e ) {

                if ( onError ) {

                    onError( e );

                } else {

                    console.error( e );

                }

                scope.manager.itemError( url );
                scope.manager.itemEnd( url );

            };

            const loader = new THREE.FileLoader( this.manager );

            loader.setPath( this.path );
            loader.setResponseType( 'arraybuffer' );
            loader.setRequestHeader( this.requestHeader );
            loader.setWithCredentials( this.withCredentials );

            loader.load( url, function ( data ) {

                try {

                    scope.parse( data, resourcePath, function ( gltf ) {

                        onLoad( gltf );

                        scope.manager.itemEnd( url );

                    }, _onError );

                } catch ( e ) {

                    _onError( e );

                }

            }, onProgress, _onError );

        }

        setDRACOLoader( dracoLoader ) {

            this.dracoLoader = dracoLoader;
            return this;

        }

        setDDSLoader() {

            throw new Error(

                'THREE.GLTFLoader: "DDSLoader" has been removed. Use "setKTX2Loader" instead.'

            );

        }

        setKTX2Loader( ktx2Loader ) {

            this.ktx2Loader = ktx2Loader;
            return this;

        }

        setMeshoptDecoder( meshoptDecoder ) {

            this.meshoptDecoder = meshoptDecoder;
            return this;

        }

        register( callback ) {

            if ( this.pluginCallbacks.indexOf( callback ) === - 1 ) {

                this.pluginCallbacks.push( callback );

            }

            return this;

        }

        unregister( callback ) {

            if ( this.pluginCallbacks.indexOf( callback ) !== - 1 ) {

                this.pluginCallbacks.splice( this.pluginCallbacks.indexOf( callback ), 1 );

            }

            return this;

        }

        parse( data, path, onLoad, onError ) {

            let content;
            const extensions = {};
            const plugins = {};

            if ( typeof data === 'string' ) {

                content = data;

            } else {

                const magic = THREE.LoaderUtils.decodeText( new Uint8Array( data, 0, 4 ) );

                if ( magic === BINARY_EXTENSION_HEADER_MAGIC ) {

                    try {

                        extensions[ EXTENSIONS.KHR_BINARY_GLTF ] = new GLTFBinaryExtension( data );

                    } catch ( error ) {

                        if ( onError ) onError( error );
                        return;

                    }

                    content = extensions[ EXTENSIONS.KHR_BINARY_GLTF ].content;

                } else {

                    content = THREE.LoaderUtils.decodeText( new Uint8Array( data ) );

                }

            }

            const json = JSON.parse( content );

            if ( json.asset === undefined || json.asset.version[ 0 ] < 2 ) {

                if ( onError ) onError( new Error( 'THREE.GLTFLoader: Unsupported asset. glTF versions >=2.0 are supported.' ) );
                return;

            }

            const parser = new GLTFParser( json, {

                path: path || this.resourcePath || '',
                crossOrigin: this.crossOrigin,
                requestHeader: this.requestHeader,
                manager: this.manager,
                ktx2Loader: this.ktx2Loader,
                meshoptDecoder: this.meshoptDecoder

            } );

            parser.fileLoader.setRequestHeader( this.requestHeader );

            for ( let i = 0; i < this.pluginCallbacks.length; i ++ ) {

                const plugin = this.pluginCallbacks[ i ]( parser );
                plugins[ plugin.name ] = plugin;

                // Workaround to avoid determining as unknown extension
                // in addUnknownExtensionsToUserData().
                // Remove this workaround if we move all the existing
                // extension handlers to plugin system
                extensions[ plugin.name ] = true;

            }

            if ( json.extensionsUsed ) {

                for ( let i = 0; i < json.extensionsUsed.length; ++ i ) {

                    const extensionName = json.extensionsUsed[ i ];
                    const extensionsRequired = json.extensionsRequired || [];

                    switch ( extensionName ) {

                        case EXTENSIONS.KHR_LIGHTS_PUNCTUAL:
                            extensions[ extensionName ] = new GLTFLightsExtension( parser );
                            break;

                        case EXTENSIONS.KHR_MATERIALS_CLEARCOAT:
                            extensions[ extensionName ] = new GLTFMaterialsClearcoatExtension( parser );
                            break;

                        case EXTENSIONS.KHR_MATERIALS_IOR:
                            extensions[ extensionName ] = new GLTFMaterialsIorExtension( parser );
                            break;

                        case EXTENSIONS.KHR_MATERIALS_SPECULAR:
                            extensions[ extensionName ] = new GLTFMaterialsSpecularExtension( parser );
                            break;

                        case EXTENSIONS.KHR_MATERIALS_TRANSMISSION:
                            extensions[ extensionName ] = new GLTFMaterialsTransmissionExtension( parser );
                            break;

                        case EXTENSIONS.KHR_MATERIALS_VOLUME:
                            extensions[ extensionName ] = new GLTFMaterialsVolumeExtension( parser );
                            break;

                        case EXTENSIONS.KHR_TEXTURE_BASISU:
                            extensions[ extensionName ] = new GLTFTextureBasisUExtension( parser );
                            break;

                        case EXTENSIONS.KHR_TEXTURE_TRANSFORM:
                            extensions[ extensionName ] = new GLTFTextureTransformExtension( parser );
                            break;

                        case EXTENSIONS.KHR_MESH_QUANTIZATION:
                            extensions[ extensionName ] = new GLTFMeshQuantizationExtension( parser );
                            break;

                        case EXTENSIONS.EXT_TEXTURE_WEBP:
                            extensions[ extensionName ] = new GLTFTextureWebPExtension( parser );
                            break;

                        case EXTENSIONS.EXT_MESHOPT_COMPRESSION:
                            extensions[ extensionName ] = new GLTFMeshoptCompression( parser );
                            break;

                        default:

                            if ( extensionsRequired.indexOf( extensionName ) >= 0 && plugins[ extensionName ] === undefined ) {

                                console.warn( 'THREE.GLTFLoader: Unknown extension "' + extensionName + '".' );

                            }

                    }

                }

            }

            parser.setExtensions( extensions );
            parser.setPlugins( plugins );
            parser.parse( onLoad, onError );

        }

        parseAsync( data, path ) {

            const scope = this;

            return new Promise( function ( resolve, reject ) {

                scope.parse( data, path, resolve, reject );

            } );

        }

    }

    /* GLTFREGISTRY */

    function GLTFRegistry() {

        let objects = {};

        return {

            get: function ( key ) {

                return objects[ key ];

            },

            add: function ( key, object ) {

                objects[ key ] = object;

            },

            remove: function ( key ) {

                delete objects[ key ];

            },

            removeAll: function () {

                objects = {};

            }

        };

    }

    /*********************************/
    /********** EXTENSIONS ***********/
    /*********************************/

    const EXTENSIONS = {
        KHR_BINARY_GLTF: 'KHR_binary_glTF',
        KHR_DRACO_MESH_COMPRESSION: 'KHR_draco_mesh_compression',
        KHR_LIGHTS_PUNCTUAL: 'KHR_lights_punctual',
        KHR_MATERIALS_CLEARCOAT: 'KHR_materials_clearcoat',
        KHR_MATERIALS_IOR: 'KHR_materials_ior',
        KHR_MATERIALS_SPECULAR: 'KHR_materials_specular',
        KHR_MATERIALS_TRANSMISSION: 'KHR_materials_transmission',
        KHR_MATERIALS_VOLUME: 'KHR_materials_volume',
        KHR_TEXTURE_BASISU: 'KHR_texture_basisu',
        KHR_TEXTURE_TRANSFORM: 'KHR_texture_transform',
        KHR_MESH_QUANTIZATION: 'KHR_mesh_quantization',
        EXT_TEXTURE_WEBP: 'EXT_texture_webp',
        EXT_MESHOPT_COMPRESSION: 'EXT_meshopt_compression'
    };

    /**
     * Punctual Lights Extension
     *
     * Specification: https://github.com/KhronosGroup/glTF/tree/master/extensions/2.0/Khronos/KHR_lights_punctual
     */
    class GLTFLightsExtension {

        constructor( parser ) {

            this.parser = parser;
            this.name = EXTENSIONS.KHR_LIGHTS_PUNCTUAL;

            this.lightCache = new Map();

        }

        createLight( lightIndex ) {

            const parser = this.parser;
            const json = parser.json;

            const lightDef = json.extensions[ this.name ].lights[ lightIndex ];

            let lightNode;

            const color = new THREE.Color( 0xffffff );

            if ( lightDef.color !== undefined ) color.fromArray( lightDef.color );

            const range = lightDef.range !== undefined ? lightDef.range : 0;

            switch ( lightDef.type ) {

                case 'directional':
                    lightNode = new THREE.DirectionalLight( color );
                    lightNode.target.position.set( 0, 0, - 1 );
                    lightNode.add( lightNode.target );
                    break;

                case 'point':
                    lightNode = new THREE.PointLight( color );
                    lightNode.distance = range;
                    break;

                case 'spot':
                    lightNode = new THREE.SpotLight( color );
                    lightNode.distance = range;
                    // Handle spotlight properties.
                    lightDef.spot = lightDef.spot || {};
                    lightDef.spot.innerConeAngle = lightDef.spot.innerConeAngle !== undefined ? lightDef.spot.innerConeAngle : 0;
                    lightDef.spot.outerConeAngle = lightDef.spot.outerConeAngle !== undefined ? lightDef.spot.outerConeAngle : Math.PI / 4.0;
                    lightNode.angle = lightDef.spot.outerConeAngle;
                    lightNode.penumbra = 1.0 - lightDef.spot.innerConeAngle / lightDef.spot.outerConeAngle;
                    lightNode.target.position.set( 0, 0, - 1 );
                    lightNode.add( lightNode.target );
                    break;

                default:
                    console.warn( 'THREE.GLTFLoader: Unexpected light type: ' + lightDef.type );
                    return null;

            }

            // Some lights (e.g. spot) default to a position other than the origin. Reset the position
            // here, because node-level parsing will only override position if explicitly specified.
            lightNode.position.set( 0, 0, 0 );

            lightNode.decay = 2;

            assignExtrasToUserData( lightNode, lightDef );

            if ( lightDef.intensity !== undefined ) lightNode.intensity = lightDef.intensity;

            lightNode.name = parser.createUniqueName( lightDef.name || ( 'light_' + lightIndex ) );

            this.lightCache.set( lightIndex, lightNode );

            return Promise.resolve( lightNode );

        }

        loadLight( lightIndex ) {

            const parser = this.parser;

            return this.createLight( lightIndex ).then( function ( light ) {

                return parser.associations.get( light );

            } );

        }

    }

    /**
     * Clearcoat Materials Extension
     *
     * Specification: https://github.com/KhronosGroup/glTF/tree/master/extensions/2.0/Khronos/KHR_materials_clearcoat
     */
    class GLTFMaterialsClearcoatExtension {

        constructor( parser ) {

            this.parser = parser;
            this.name = EXTENSIONS.KHR_MATERIALS_CLEARCOAT;

        }

        extendMaterialParams( materialIndex, materialParams ) {

            const parser = this.parser;
            const materialDef = parser.json.materials[ materialIndex ];

            if ( ! materialDef.extensions || ! materialDef.extensions[ this.name ] ) {

                return Promise.resolve();

            }

            const pending = [];

            const extension = materialDef.extensions[ this.name ];

            if ( extension.clearcoatFactor !== undefined ) {

                materialParams.clearcoat = extension.clearcoatFactor;

            }

            if ( extension.clearcoatTexture !== undefined ) {

                pending.push( parser.assignTexture( materialParams, 'clearcoatMap', extension.clearcoatTexture ) );

            }

            if ( extension.clearcoatRoughnessFactor !== undefined ) {

                materialParams.clearcoatRoughness = extension.clearcoatRoughnessFactor;

            }

            if ( extension.clearcoatRoughnessTexture !== undefined ) {

                pending.push( parser.assignTexture( materialParams, 'clearcoatRoughnessMap', extension.clearcoatRoughnessTexture ) );

            }

            if ( extension.clearcoatNormalTexture !== undefined ) {

                pending.push( parser.assignTexture( materialParams, 'clearcoatNormalMap', extension.clearcoatNormalTexture ) );

                if ( extension.clearcoatNormalTexture.scale !== undefined ) {

                    const scale = extension.clearcoatNormalTexture.scale;

                    materialParams.clearcoatNormalScale = new THREE.Vector2( scale, scale );

                }

            }

            return Promise.all( pending );

        }

    }

    /**
     * IOR Materials Extension
     *
     * Specification: https://github.com/KhronosGroup/glTF/tree/master/extensions/2.0/Khronos/KHR_materials_ior
     */
    class GLTFMaterialsIorExtension {

        constructor( parser ) {

            this.parser = parser;
            this.name = EXTENSIONS.KHR_MATERIALS_IOR;

        }

        extendMaterialParams( materialIndex, materialParams ) {

            const parser = this.parser;
            const materialDef = parser.json.materials[ materialIndex ];

            if ( ! materialDef.extensions || ! materialDef.extensions[ this.name ] ) {

                return Promise.resolve();

            }

            const extension = materialDef.extensions[ this.name ];

            if ( extension.ior !== undefined ) {

                materialParams.ior = extension.ior;

            }

            return Promise.resolve();

        }

    }

    /**
     * Specular Materials Extension
     *
     * Specification: https://github.com/KhronosGroup/glTF/tree/master/extensions/2.0/Khronos/KHR_materials_specular
     */
    class GLTFMaterialsSpecularExtension {

        constructor( parser ) {

            this.parser = parser;
            this.name = EXTENSIONS.KHR_MATERIALS_SPECULAR;

        }

        extendMaterialParams( materialIndex, materialParams ) {

            const parser = this.parser;
            const materialDef = parser.json.materials[ materialIndex ];

            if ( ! materialDef.extensions || ! materialDef.extensions[ this.name ] ) {

                return Promise.resolve();

            }

            const pending = [];

            const extension = materialDef.extensions[ this.name ];

            if ( extension.specularFactor !== undefined ) {

                materialParams.specularIntensity = extension.specularFactor;

            }

            if ( extension.specularTexture !== undefined ) {

                pending.push( parser.assignTexture( materialParams, 'specularIntensityMap', extension.specularTexture ) );

            }

            if ( extension.specularColorFactor !== undefined ) {

                materialParams.specularColor = new THREE.Color().fromArray( extension.specularColorFactor );

            }

            if ( extension.specularColorTexture !== undefined ) {

                pending.push( parser.assignTexture( materialParams, 'specularColorMap', extension.specularColorTexture ) );

            }

            return Promise.all( pending );

        }

    }

    /**
     * Transmission Materials Extension
     *
     * Specification: https://github.com/KhronosGroup/glTF/tree/master/extensions/2.0/Khronos/KHR_materials_transmission
     */
    class GLTFMaterialsTransmissionExtension {

        constructor( parser ) {

            this.parser = parser;
            this.name = EXTENSIONS.KHR_MATERIALS_TRANSMISSION;

        }

        extendMaterialParams( materialIndex, materialParams ) {

            const parser = this.parser;
            const materialDef = parser.json.materials[ materialIndex ];

            if ( ! materialDef.extensions || ! materialDef.extensions[ this.name ] ) {

                return Promise.resolve();

            }

            const pending = [];

            const extension = materialDef.extensions[ this.name ];

            if ( extension.transmissionFactor !== undefined ) {

                materialParams.transmission = extension.transmissionFactor;

            }

            if ( extension.transmissionTexture !== undefined ) {

                pending.push( parser.assignTexture( materialParams, 'transmissionMap', extension.transmissionTexture ) );

            }

            return Promise.all( pending );

        }

    }

    /**
     * Volume Materials Extension
     *
     * Specification: https://github.com/KhronosGroup/glTF/tree/master/extensions/2.0/Khronos/KHR_materials_volume
     */
    class GLTFMaterialsVolumeExtension {

        constructor( parser ) {

            this.parser = parser;
            this.name = EXTENSIONS.KHR_MATERIALS_VOLUME;

        }

        extendMaterialParams( materialIndex, materialParams ) {

            const parser = this.parser;
            const materialDef = parser.json.materials[ materialIndex ];

            if ( ! materialDef.extensions || ! materialDef.extensions[ this.name ] ) {

                return Promise.resolve();

            }

            const pending = [];

            const extension = materialDef.extensions[ this.name ];

            materialParams.thickness = extension.thicknessFactor !== undefined ? extension.thicknessFactor : 0;

            if ( extension.thicknessTexture !== undefined ) {

                pending.push( parser.assignTexture( materialParams, 'thicknessMap', extension.thicknessTexture ) );

            }

            if ( extension.attenuationDistance !== undefined ) {

                materialParams.attenuationDistance = extension.attenuationDistance;

            }

            if ( extension.attenuationColor !== undefined ) {

                materialParams.attenuationColor = new THREE.Color().fromArray( extension.attenuationColor );

            }

            return Promise.all( pending );

        }

    }

    /**
     * BasisU Texture Extension
     *
     * Specification: https://github.com/KhronosGroup/glTF/tree/master/extensions/2.0/Khronos/KHR_texture_basisu
     */
    class GLTFTextureBasisUExtension {

        constructor( parser ) {

            this.parser = parser;
            this.name = EXTENSIONS.KHR_TEXTURE_BASISU;

        }

        loadTexture( textureIndex ) {

            const parser = this.parser;
            const json = parser.json;

            const textureDef = json.textures[ textureIndex ];

            if ( ! textureDef.extensions || ! textureDef.extensions[ this.name ] ) {

                return null;

            }

            const extension = textureDef.extensions[ this.name ];
            const source = json.images[ extension.source ];
            const loader = parser.options.ktx2Loader;

            if ( ! loader ) {

                console.warn( 'THREE.GLTFLoader: setKTX2Loader must be called before loading KTX2 textures.' );
                return null;

            }

            return parser.loadTextureImage( textureIndex, source, loader );

        }

    }

    /**
     * WebP Texture Extension
     *
     * Specification: https://github.com/KhronosGroup/glTF/tree/master/extensions/2.0/Vendor/EXT_texture_webp
     */
    class GLTFTextureWebPExtension {

        constructor( parser ) {

            this.parser = parser;
            this.name = EXTENSIONS.EXT_TEXTURE_WEBP;

        }

        loadTexture( textureIndex ) {

            const parser = this.parser;
            const json = parser.json;

            const textureDef = json.textures[ textureIndex ];

            if ( ! textureDef.extensions || ! textureDef.extensions[ this.name ] ) {

                return null;

            }

            const extension = textureDef.extensions[ this.name ];
            const source = json.images[ extension.source ];

            return parser.loadTextureImage( textureIndex, source );

        }

    }

    /**
     * meshopt Compression Extension
     *
     * Specification: https://github.com/KhronosGroup/glTF/tree/master/extensions/2.0/Vendor/EXT_meshopt_compression
     */
    class GLTFMeshoptCompression {

        constructor( parser ) {

            this.parser = parser;
            this.name = EXTENSIONS.EXT_MESHOPT_COMPRESSION;

        }

        loadBufferView( bufferViewIndex ) {

            const parser = this.parser;
            const json = parser.json;

            const bufferView = json.bufferViews[ bufferViewIndex ];

            if ( ! bufferView.extensions || ! bufferView.extensions[ this.name ] ) {

                return null;

            }

            const extensionDef = bufferView.extensions[ this.name ];

            const buffer = json.buffers[ extensionDef.buffer ];

            const decoder = parser.options.meshoptDecoder;

            if ( ! decoder || ! decoder.supported ) {

                console.error( 'THREE.GLTFLoader: setMeshoptDecoder must be called before loading compressed files.' );
                return null;

            }

            const byteOffset = extensionDef.byteOffset || 0;
            const byteLength = extensionDef.byteLength || 0;

            const count = extensionDef.count;
            const stride = extensionDef.byteStride;

            const result = new ArrayBuffer( count * stride );

            const source = parser.getDependency( 'buffer', buffer ).then( function ( buffer ) {

                const view = new Uint8Array( buffer, byteOffset, byteLength );

                return decoder.decodeGltfBuffer( view, count, stride, extensionDef.mode, extensionDef.filter );

            } );

            return Promise.resolve( { buffer: result, byteOffset: 0, byteLength: result.byteLength } );

        }

    }

    /*********************************/
    /********** INTERPOLATION ********/
    /*********************************/

    // Spline Interpolation
    // Specification: https://github.com/KhronosGroup/glTF/blob/master/specification/2.0/README.md#appendix-c-spline-interpolation
    class GLTFCubicSplineInterpolant extends THREE.Interpolant {

        constructor( parameterPositions, sampleValues, sampleSize, resultBuffer ) {

            super( parameterPositions, sampleValues, sampleSize, resultBuffer );

        }

        copySampleValue_( index ) {

            // Copies a sample value to the result buffer. See description of glTF
            // CUBICSPLINE values layout in interpolate_() function below.

            const result = this.resultBuffer,
                values = this.sampleValues,
                valueSize = this.valueSize,
                offset = index * valueSize * 3 + valueSize;

            for ( let i = 0; i < valueSize; i ++ ) {

                result[ i ] = values[ offset + i ];

            }

            return result;

        }

        interpolate_( i1, t0, t, t1 ) {

            const result = this.resultBuffer;
            const values = this.sampleValues;
            const stride = this.valueSize;

            const stride2 = stride * 2;
            const stride3 = stride * 3;

            const td = t1 - t0;

            const p = ( t - t0 ) / td;
            const pp = p * p;
            const ppp = pp * p;

            const offset1 = i1 * stride3;
            const offset0 = offset1 - stride3;

            const s2 = - 2 * ppp + 3 * pp;
            const s3 = ppp - pp;
            const s0 = 1 - s2;
            const s1 = s3 - pp + p;

            // Layout of keyframe output values for CUBICSPLINE animations:
            //   [ inTangent_1, splineVertex_1, outTangent_1, inTangent_2, splineVertex_2, ... ]
            for ( let i = 0; i < stride; i ++ ) {

                const p0 = values[ offset0 + i + stride ]; // splineVertex_k
                const m0 = values[ offset0 + i + stride2 ] * td; // outTangent_k * (t_k+1 - t_k)
                const p1 = values[ offset1 + i + stride ]; // splineVertex_k+1
                const m1 = values[ offset1 + i ] * td; // inTangent_k+1 * (t_k+1 - t_k)

                result[ i ] = s0 * p0 + s1 * m0 + s2 * p1 + s3 * m1;

            }

            return result;

        }

    }

    const _q = new THREE.Quaternion();

    class GLTFCubicSplineQuaternionInterpolant extends GLTFCubicSplineInterpolant {

        interpolate_( i1, t0, t, t1 ) {

            const result = super.interpolate_( i1, t0, t, t1 );

            _q.fromArray( result ).normalize().toArray( result );

            return result;

        }

    }

    /*********************************/
    /********** INTERNALS ************/
    /*********************************/

    /* CONSTANTS */

    const WEBGL_CONSTANTS = {
        FLOAT: 5126,
        //FLOAT_MAT2: 35674,
        FLOAT_MAT3: 35675,
        FLOAT_MAT4: 35676,
        FLOAT_VEC2: 35664,
        FLOAT_VEC3: 35665,
        FLOAT_VEC4: 35666,
        LINEAR: 9729,
        REPEAT: 10497,
        SAMPLER_2D: 35678,
        POINTS: 0,
        LINES: 1,
        LINE_LOOP: 2,
        LINE_STRIP: 3,
        TRIANGLES: 4,
        TRIANGLE_STRIP: 5,
        TRIANGLE_FAN: 6,
        UNSIGNED_BYTE: 5121,
        UNSIGNED_SHORT: 5123
    };

    const WEBGL_COMPONENT_TYPES = {
        5120: Int8Array,
        5121: Uint8Array,
        5122: Int16Array,
        5123: Uint16Array,
        5125: Uint32Array,
        5126: Float32Array
    };

    const WEBGL_FILTERS = {
        9728: THREE.NearestFilter,
        9729: THREE.LinearFilter,
        9984: THREE.NearestMipmapNearestFilter,
        9985: THREE.LinearMipmapNearestFilter,
        9986: THREE.NearestMipmapLinearFilter,
        9987: THREE.LinearMipmapLinearFilter
    };

    const WEBGL_WRAPPINGS = {
        33071: THREE.ClampToEdgeWrapping,
        33648: THREE.MirroredRepeatWrapping,
        10497: THREE.RepeatWrapping
    };

    const WEBGL_TYPE_SIZES = {
        'SCALAR': 1,
        'VEC2': 2,
        'VEC3': 3,
        'VEC4': 4,
        'MAT2': 4,
        'MAT3': 9,
        'MAT4': 16
    };

    const ATTRIBUTES = {
        POSITION: 'position',
        NORMAL: 'normal',
        TANGENT: 'tangent',
        TEXCOORD_0: 'uv',
        TEXCOORD_1: 'uv2',
        COLOR_0: 'color',
        WEIGHTS_0: 'skinWeight',
        JOINTS_0: 'skinIndex',
    };

    const PATH_PROPERTIES = {
        scale: 'scale',
        translation: 'position',
        rotation: 'quaternion',
        weights: 'morphTargetInfluences'
    };

    const INTERPOLATION = {
        CUBICSPLINE: undefined, // We use a custom interpolant (GLTFCubicSplineInterpolant) for CUBICSPLINE tracks. Each
                                // keyframe track will be initialized with a default interpolation type, then modified.
        LINEAR: THREE.InterpolateLinear,
        STEP: THREE.InterpolateDiscrete
    };

    const ALPHA_MODES = {
        OPAQUE: 'OPAQUE',
        MASK: 'MASK',
        BLEND: 'BLEND'
    };

    const MIME_TYPE_FORMATS = {
        'image/png': THREE.RGBAFormat,
        'image/jpeg': THREE.RGBFormat
    };

    /* UTILITY FUNCTIONS */

    function resolveURL( url, path ) {

        // Invalid URL
        if ( typeof url !== 'string' || url === '' ) return '';

        // Host Relative URL
        if ( /^https?:\/\//i.test( path ) && /^\//.test( url ) ) {

            path = path.replace( /(^https?:\/\/[^\/]+).*/i, '$1' );

        }

        // Absolute URL http://, https://, //
        if ( /^(https?:)?\/\//i.test( url ) ) return url;

        // Data URI
        if ( /^data:.*,.*$/i.test( url ) ) return url;

        // Blob URL
        if ( /^blob:.*$/i.test( url ) ) return url;

        // Relative URL
        return path + url;

    }

    /**
     * Specification: https://github.com/KhronosGroup/glTF/blob/master/specification/2.0/README.md#default-material
     */
    function createDefaultMaterial( cache ) {

        if ( cache[ 'DefaultMaterial' ] === undefined ) {

            cache[ 'DefaultMaterial' ] = new THREE.MeshStandardMaterial( {
                color: 0xFFFFFF,
                emissive: 0x000000,
                metalness: 1,
                roughness: 1,
                transparent: false,
                depthTest: true,
                side: THREE.FrontSide
            } );

        }

        return cache[ 'DefaultMaterial' ];

    }

    function addUnknownExtensionsToUserData( knownExtensions, object, objectDef ) {

        // Add unknown glTF extensions to an object's userData.

        for ( const name in objectDef.extensions ) {

            if ( knownExtensions[ name ] === undefined ) {

                object.userData.gltfExtensions = object.userData.gltfExtensions || {};
                object.userData.gltfExtensions[ name ] = objectDef.extensions[ name ];

            }

        }

    }

    /**
     * @param {THREE.Object3D} object
     * @param {GLTF.Animation} animationDef
     */
    function addAnimation( object, animationDef ) {

        const tracks = [];

        const target = object;
        const name = object.name ? object.name : 'Animation';

        const samplers = animationDef.samplers;
        const channels = animationDef.channels;

        for ( let i = 0, il = channels.length; i < il; i ++ ) {

            const channel = channels[ i ];
            const sampler = samplers[ channel.sampler ];

            if ( channel.target.node !== undefined ) {

                console.warn( 'THREE.GLTFLoader: Animation channel target node is not yet supported.' );

            }

            const target = object;
            const path = channel.target.path;

            let interpolation;

            if ( sampler.interpolation !== undefined ) {

                interpolation = INTERPOLATION[ sampler.interpolation ];

            }

            const targetNames = [];

            if ( PATH_PROPERTIES[ path ] === 'morphTargetInfluences' ) {

                // When animating morph targets, glTF spec says that the weights should be
                // animated as an array of weight values, where each weight is applied to a
                // separate target. In three.js, morph targets are instead animated by name,
                // so we need to transform the glTF array of weights into a set of named
                // morph target animations.

                if ( target.isMesh === true && target.morphTargetInfluences ) {

                    const morphTargetNames = target.morphTargetDictionary;

                    for ( const key in morphTargetNames ) {

                        targetNames.push( morphTargetNames[ key ] );

                    }

                }

            } else {

                targetNames.push( PATH_PROPERTIES[ path ] );

            }

            let outputArray;

            if ( sampler.output === undefined ) {

                console.warn( 'THREE.GLTFLoader: Animation sampler missing output.' );
                continue;

            }

            outputArray = sampler.output;

            for ( let j = 0, jl = targetNames.length; j < jl; j ++ ) {

                const track = new THREE.KeyframeTrack(
                    targetNames[ j ],
                    sampler.input,
                    outputArray,
                    interpolation
                );

                // Override interpolation with custom factory method.
                if ( sampler.interpolation === 'CUBICSPLINE' ) {

                    if ( PATH_PROPERTIES[ path ] === 'quaternion' ) {

                        track.createInterpolant = function ( result ) {

                            return new GLTFCubicSplineQuaternionInterpolant( this.times, this.values, this.getValueSize(), result );

                        };

                    } else {

                        track.createInterpolant = function ( result ) {

                            return new GLTFCubicSplineInterpolant( this.times, this.values, this.getValueSize(), result );

                        };

                    }

                    track.createInterpolant.isInterpolantFactoryMethod = true;

                }

                tracks.push( track );

            }

        }

        if ( tracks.length === 0 ) return null;

        const animation = new THREE.AnimationClip( name, undefined, tracks );
        animation.uuid = animationDef.uuid !== undefined ? animationDef.uuid : THREE.MathUtils.generateUUID();

        return animation;

    }

    /**
     * Specification: https://github.com/KhronosGroup/glTF/blob/master/specification/2.0/README.md#morph-targets
     *
     * @param {THREE.Mesh} mesh
     * @param {Array<GLTF.Mesh>} meshes
     * @param {GLTF.Parser} parser
     */
    function addMorphTargets( mesh, meshes, parser ) {

        const meshDef = meshes[ mesh.userData.gltfMeshIndex ];

        if ( meshDef.weights !== undefined ) {

            if ( mesh.morphTargetInfluences.length !== meshDef.weights.length ) {

                console.warn( 'THREE.GLTFLoader: Length of meshDef.weights does not match number of morph targets.' );

            }

            for ( let i = 0, il = meshDef.weights.length; i < il; i ++ ) {

                mesh.morphTargetInfluences[ i ] = meshDef.weights[ i ];

            }

        }

        if ( meshDef.extras && Array.isArray( meshDef.extras.targetNames ) ) {

            const targetNames = meshDef.extras.targetNames;

            if ( mesh.morphTargetInfluences.length === targetNames.length ) {

                mesh.morphTargetDictionary = {};

                for ( let i = 0, il = targetNames.length; i < il; i ++ ) {

                    mesh.morphTargetDictionary[ targetNames[ i ] ] = i;

                }

            } else {

                console.warn( 'THREE.GLTFLoader: Length of targetNames array does not match number of morph targets.' );

            }

        }

        // .extras has user-defined data, so check that .extras.targetNames is an array.
        if ( meshDef.extras && Array.isArray( meshDef.extras.targetNames ) ) {

            const targetNames = meshDef.extras.targetNames;

            if ( mesh.morphTargetInfluences.length === targetNames.length ) {

                mesh.morphTargetDictionary = {};

                for ( let i = 0, il = targetNames.length; i < il; i ++ ) {

                    mesh.morphTargetDictionary[ targetNames[ i ] ] = i;

                }

            } else {

                console.warn( 'THREE.GLTFLoader: Length of targetNames array does not match number of morph targets.' );

            }

        }

    }

    /**
     * @param {THREE.Mesh} mesh
     * @param {GLTF.Mesh} meshDef
     */
    function updateMorphTargets( mesh, meshDef ) {

        if ( meshDef.weights !== undefined ) {

            for ( let i = 0, il = meshDef.weights.length; i < il; i ++ ) {

                mesh.morphTargetInfluences[ i ] = meshDef.weights[ i ];

            }

        }

        // .extras has user-defined data, so check that .extras.targetNames is an array.
        if ( meshDef.extras && Array.isArray( meshDef.extras.targetNames ) ) {

            const targetNames = meshDef.extras.targetNames;

            if ( mesh.morphTargetInfluences.length === targetNames.length ) {

                mesh.morphTargetDictionary = {};

                for ( let i = 0, il = targetNames.length; i < il; i ++ ) {

                    mesh.morphTargetDictionary[ targetNames[ i ] ] = i;

                }

            } else {

                console.warn( 'THREE.GLTFLoader: Length of targetNames array does not match number of morph targets.' );

            }

        }

    }

    function assignExtrasToUserData( object, gltfDef ) {

        if ( gltfDef.extras !== undefined ) {

            if ( typeof gltfDef.extras === 'object' ) {

                Object.assign( object.userData, gltfDef.extras );

            } else {

                console.warn( 'THREE.GLTFLoader: Ignoring primitive type .extras, ' + gltfDef.extras );

            }

        }

    }

    /**
     * Specification: https://github.com/KhronosGroup/glTF/blob/master/specification/2.0/README.md#images
     * @param {number} imageIndex
     * @return {Promise<THREE.Texture>}
     */
    function loadImage( imageIndex ) {

        const parser = this;
        const json = parser.json;
        const options = parser.options;

        const imageDef = json.images[ imageIndex ];
        const loader = options.manager.getHandler( imageDef.uri );

        if ( loader !== null ) {

            return loader.load( imageDef.uri );

        }

        let sourceURI = imageDef.uri;
        let isObjectURL = false;

        if ( sourceURI === undefined ) {

            sourceURI = parser.getDependency( 'bufferView', imageDef.bufferView ).then( function ( bufferView ) {

                isObjectURL = true;
                const blob = new Blob( [ bufferView ], { type: imageDef.mimeType } );
                sourceURI = URL.createObjectURL( blob );
                return sourceURI;

            } );

        }

        return Promise.resolve( sourceURI ).then( function ( sourceURI ) {

            return new Promise( function ( resolve, reject ) {

                const onLoad = function ( image ) {

                    if ( isObjectURL === true ) {

                        URL.revokeObjectURL( sourceURI );

                    }

                    resolve( image );

                };

                const onError = function () {

                    if ( isObjectURL === true ) {

                        URL.revokeObjectURL( sourceURI );

                    }

                    reject();

                };

                const texture = new THREE.Texture();

                texture.image = new Image();

                texture.image.addEventListener( 'load', onLoad );
                texture.image.addEventListener( 'error', onError );

                texture.image.src = sourceURI;

            } );

        } ).then( function ( image ) {

            const texture = new THREE.Texture( image );
            texture.flipY = false;

            if ( imageDef.name ) texture.name = imageDef.name;

            assignExtrasToUserData( texture, imageDef );

            return texture;

        } );

    }

    /**
     * Specification: https://github.com/KhronosGroup/glTF/blob/master/specification/2.0/README.md#skins
     * @param {number} skinIndex
     * @return {Promise<Object>}
     */
    function loadSkin( skinIndex ) {

        const parser = this;
        const json = parser.json;

        const skinDef = json.skins[ skinIndex ];

        const skinEntry = { joints: skinDef.joints };

        if ( skinDef.inverseBindMatrices === undefined ) {

            return Promise.resolve( skinEntry );

        }

        return parser.getDependency( 'accessor', skinDef.inverseBindMatrices ).then( function ( accessor ) {

            skinEntry.inverseBindMatrices = accessor;

            return skinEntry;

        } );

    }

    /**
     * Specification: https://github.com/KhronosGroup/glTF/blob/master/specification/2.0/README.md#animations
     * @param {number} animationIndex
     * @return {Promise<THREE.AnimationClip>}
     */
    function loadAnimation( animationIndex ) {

        const parser = this;
        const json = parser.json;

        const animationDef = json.animations[ animationIndex ];

        return parser.getDependency( 'accessor', animationDef.samplers[ 0 ].input ).then( function ( inputAccessor ) {

            const tracks = [];

            for ( let i = 0, il = animationDef.channels.length; i < il; i ++ ) {

                const channel = animationDef.channels[ i ];
                const sampler = animationDef.samplers[ channel.sampler ];

                if ( channel.target.node === undefined ) continue;

                const input = inputAccessor;
                const output = parser.getDependency( 'accessor', sampler.output );

                const target = parser.getDependency( 'node', channel.target.node );

                const interpolation = sampler.interpolation !== undefined ? INTERPOLATION[ sampler.interpolation ] : THREE.InterpolateLinear;

                const targetName = channel.target.path;

                tracks.push( Promise.all( [ input, output, target ] ).then( function ( results ) {

                    const input = results[ 0 ];
                    const output = results[ 1 ];
                    const target = results[ 2 ];

                    let outputArray;

                    if ( sampler.output === undefined ) {

                        console.warn( 'THREE.GLTFLoader: Animation sampler missing output.' );
                        return null;

                    }

                    outputArray = output;

                    let track;

                    if ( PATH_PROPERTIES[ targetName ] === 'morphTargetInfluences' ) {

                        const mesh = target;
                        const weights = [];

                        for ( let j = 0, jl = outputArray.length; j < jl; j ++ ) {

                            weights.push( outputArray[ j ] );

                        }

                        track = new THREE.NumberKeyframeTrack(
                            targetName,
                            input,
                            weights,
                            interpolation
                        );

                    } else {

                        track = new THREE.KeyframeTrack(
                            targetName,
                            input,
                            outputArray,
                            interpolation
                        );

                    }

                    // Override interpolation with custom factory method.
                    if ( sampler.interpolation === 'CUBICSPLINE' ) {

                        if ( PATH_PROPERTIES[ targetName ] === 'quaternion' ) {

                            track.createInterpolant = function ( result ) {

                                return new GLTFCubicSplineQuaternionInterpolant( this.times, this.values, this.getValueSize(), result );

                            };

                        } else {

                            track.createInterpolant = function ( result ) {

                                return new GLTFCubicSplineInterpolant( this.times, this.values, this.getValueSize(), result );

                            };

                        }

                        track.createInterpolant.isInterpolantFactoryMethod = true;

                    }

                    return track;

                } ) );

            }

            return Promise.all( tracks ).then( function ( tracks ) {

                const tracksFiltered = tracks.filter( function ( track ) { return track !== null; } );

                if ( tracksFiltered.length === 0 ) return null;

                const animation = new THREE.AnimationClip( animationDef.name, undefined, tracksFiltered );
                animation.uuid = animationDef.uuid !== undefined ? animationDef.uuid : THREE.MathUtils.generateUUID();

                assignExtrasToUserData( animation, animationDef );

                return animation;

            } );

        } );

    }

    /**
     * Specification: https://github.com/KhronosGroup/glTF/tree/master/specification/2.0#nodes-and-hierarchy
     * @param {number} nodeIndex
     * @return {Promise<THREE.Object3D>}
     */
    function loadNode( nodeIndex ) {

        const parser = this;
        const json = parser.json;
        const extensions = parser.extensions;
        const options = parser.options;

        const nodeDef = json.nodes[ nodeIndex ];

        return ( function () {

            const pending = [];

            if ( nodeDef.mesh !== undefined ) {

                pending.push( parser.getDependency( 'mesh', nodeDef.mesh ).then( function ( mesh ) {

                    const node = mesh.clone();

                    // .isMesh is not set on the group, but should be set on children
                    if ( node.isGroup ) {

                        for ( let i = 0; i < node.children.length; i ++ ) {

                            const child = node.children[ i ];

                            if ( child.isMesh ) child.isMesh = true;

                        }

                    }

                    return node;

                } ) );

            }

            if ( nodeDef.camera !== undefined ) {

                pending.push( parser.getDependency( 'camera', nodeDef.camera ).then( function ( camera ) {

                    return camera.clone();

                } ) );

            }

            if ( nodeDef.extensions
                && nodeDef.extensions[ EXTENSIONS.KHR_LIGHTS_PUNCTUAL ]
                && nodeDef.extensions[ EXTENSIONS.KHR_LIGHTS_PUNCTUAL ].light !== undefined ) {

                pending.push( parser.getDependency( 'light', nodeDef.extensions[ EXTENSIONS.KHR_LIGHTS_PUNCTUAL ].light ).then( function ( light ) {

                    return light.clone();

                } ) );

            }

            return Promise.all( pending );

        } )().then( function ( objects ) {

            let node;

            // .isBone isn't in glTF spec. See .markDefs
            if ( nodeDef.isBone === true ) {

                node = new THREE.Bone();

            } else if ( objects.length > 1 ) {

                node = new THREE.Group();

            } else if ( objects.length === 1 ) {

                node = objects[ 0 ];

            } else {

                node = new THREE.Object3D();

            }

            if ( node !== objects[ 0 ] ) {

                for ( let i = 0; i < objects.length; i ++ ) {

                    node.add( objects[ i ] );

                }

            }

            if ( nodeDef.name !== undefined ) {

                node.name = parser.createUniqueName( nodeDef.name );

            }

            assignExtrasToUserData( node, nodeDef );

            if ( nodeDef.extensions ) addUnknownExtensionsToUserData( extensions, node, nodeDef );

            if ( nodeDef.matrix !== undefined ) {

                const matrix = new THREE.Matrix4();
                matrix.fromArray( nodeDef.matrix );
                node.applyMatrix4( matrix );

            } else {

                if ( nodeDef.translation !== undefined ) {

                    node.position.fromArray( nodeDef.translation );

                }

                if ( nodeDef.rotation !== undefined ) {

                    node.quaternion.fromArray( nodeDef.rotation );

                }

                if ( nodeDef.scale !== undefined ) {

                    node.scale.fromArray( nodeDef.scale );

                }

            }

            parser.associations.set( node, { type: 'nodes', index: nodeIndex } );

            return node;

        } );

    }

    /**
     * Specification: https://github.com/KhronosGroup/glTF/tree/master/specification/2.0#scenes
     * @param {number} sceneIndex
     * @return {Promise<THREE.Group>}
     */
    function loadScene( sceneIndex ) {

        const parser = this;
        const json = parser.json;

        const sceneDef = json.scenes[ sceneIndex ];
        const scene = new THREE.Group();
        if ( sceneDef.name !== undefined ) scene.name = parser.createUniqueName( sceneDef.name );

        assignExtrasToUserData( scene, sceneDef );

        const nodeIds = sceneDef.nodes || [];

        const pending = [];

        for ( let i = 0, il = nodeIds.length; i < il; i ++ ) {

            pending.push( parser.getDependency( 'node', nodeIds[ i ] ) );

        }

        return Promise.all( pending ).then( function ( nodes ) {

            for ( let i = 0, il = nodes.length; i < il; i ++ ) {

                scene.add( nodes[ i ] );

            }

            return scene;

        } );

    }

    /* GLTF PARSER */

    class GLTFParser {

        constructor( json = {}, options = {} ) {

            this.json = json;
            this.extensions = {};
            this.plugins = {};
            this.options = options;

            // loader object cache
            this.cache = new GLTFRegistry();

            // associations between Three.js objects and glTF elements
            this.associations = new Map();

            // BufferGeometry caching
            this.primitiveCache = {};

            // Node cache
            this.nodeCache = {};

            // Object3D instance caches
            this.meshCache = { key: null, cache: null };
            this.cameraCache = { key: null, cache: null };
            this.lightCache = { key: null, cache: null };

            // Use an ImageBitmapLoader if imageBitmaps are supported. Moves much of the
            // expensive work of uploading a texture to the GPU off the main thread.
            if ( typeof createImageBitmap !== 'undefined' && /Firefox/.test( navigator.userAgent ) === false ) {

                this.textureLoader = new THREE.ImageBitmapLoader( this.options.manager );

            } else {

                this.textureLoader = new THREE.TextureLoader( this.options.manager );

            }

            this.textureLoader.setCrossOrigin( this.options.crossOrigin );
            this.textureLoader.setRequestHeader( this.options.requestHeader );

            this.fileLoader = new THREE.FileLoader( this.options.manager );
            this.fileLoader.setResponseType( 'arraybuffer' );

            if ( this.options.crossOrigin === 'use-credentials' ) {

                this.fileLoader.setWithCredentials( true );

            }

        }

        setExtensions( extensions ) {

            this.extensions = extensions;

        }

        setPlugins( plugins ) {

            this.plugins = plugins;

        }

        parse( onLoad, onError ) {

            const parser = this;
            const json = this.json;
            const extensions = this.extensions;

            // Clear the loader cache
            this.cache.removeAll();
            this.associations.clear();

            // Mark node defs for Bone or Group creation.
            this.markDefs();

            // Fire the callback on complete
            this.getMultiDependencies( [

                'scene',
                'animation',
                'camera'

            ] ).then( function ( dependencies ) {

                const scene = dependencies.scene[ json.scene ];
                const scenes = [];

                for ( const name in dependencies.scene ) {

                    scenes.push( dependencies.scene[ name ] );

                }

                const glTF = {
                    scene: scene,
                    scenes: scenes,
                    animations: dependencies.animation,
                    cameras: dependencies.camera,
                    asset: json.asset,
                    parser: parser,
                    userData: {}
                };

                addUnknownExtensionsToUserData( extensions, glTF, json );

                onLoad( glTF );

            } ).catch( onError );

        }

        /**
         * Marks the isBone flag on nodes that are bones.
         */
        markDefs() {

            const json = this.json;

            if ( json.skins !== undefined ) {

                for ( let i = 0, il = json.skins.length; i < il; i ++ ) {

                    const skin = json.skins[ i ];
                    const joints = skin.joints;

                    for ( let j = 0, jl = joints.length; j < jl; j ++ ) {

                        const node = json.nodes[ joints[ j ] ];
                        if ( node !== undefined ) node.isBone = true;

                    }

                }

            }

        }

        /**
         * Returns the first dependency of the given type from the cache.
         * @param  {string} type
         * @return {Promise<Object>}
         */
        getDependency( type, index ) {

            const cacheKey = type + ':' + index;
            let dependency = this.cache.get( cacheKey );

            if ( ! dependency ) {

                switch ( type ) {

                    case 'scene':
                        dependency = loadScene.call( this, index );
                        break;

                    case 'node':
                        dependency = loadNode.call( this, index );
                        break;

                    case 'mesh':
                        dependency = this.loadMesh( index );
                        break;

                    case 'accessor':
                        dependency = this.loadAccessor( index );
                        break;

                    case 'bufferView':
                        dependency = this.loadBufferView( index );
                        break;

                    case 'buffer':
                        dependency = this.loadBuffer( index );
                        break;

                    case 'material':
                        dependency = this.loadMaterial( index );
                        break;

                    case 'texture':
                        dependency = this.loadTexture( index );
                        break;

                    case 'skin':
                        dependency = loadSkin.call( this, index );
                        break;

                    case 'animation':
                        dependency = loadAnimation.call( this, index );
                        break;

                    case 'camera':
                        dependency = this.loadCamera( index );
                        break;

                    case 'light':
                        dependency = extensions[ EXTENSIONS.KHR_LIGHTS_PUNCTUAL ].loadLight( index );
                        break;

                    default:
                        throw new Error( 'Unknown type: ' + type );

                }

                this.cache.add( cacheKey, dependency );

            }

            return dependency;

        }

        /**
         * Returns all dependencies of the given type from the cache.
         * @param  {string} type
         * @return {Promise<Array<Object>>}
         */
        getMultiDependencies( type ) {

            const promises = [];
            const json = this.json;

            for ( let i = 0; i < json[ type + 's' ] || 0; i ++ ) {

                promises.push( this.getDependency( type, i ) );

            }

            return Promise.all( promises ).then( function ( dependencies ) {

                const result = {};

                for ( let i = 0; i < dependencies.length; i ++ ) {

                    result[ json[ type + 's' ][ i ].name || i ] = dependencies[ i ];

                }

                return result;

            } );

        }

        /**
         * Load a buffer.
         * @param  {number} bufferIndex
         * @return {Promise<ArrayBuffer>}
         */
        loadBuffer( bufferIndex ) {

            const json = this.json;
            const bufferDef = json.buffers[ bufferIndex ];
            const loader = this.fileLoader;

            if ( bufferDef.type && bufferDef.type !== 'arraybuffer' ) {

                throw new Error( 'THREE.GLTFLoader: ' + bufferDef.type + ' buffer type is not supported.' );

            }

            // If present, GLB container is required to be the first buffer.
            if ( bufferDef.uri === undefined && bufferIndex === 0 ) {

                return Promise.resolve( this.extensions[ EXTENSIONS.KHR_BINARY_GLTF ].body );

            }

            const options = this.options;

            return new Promise( function ( resolve, reject ) {

                loader.load( resolveURL( bufferDef.uri, options.path ), resolve, undefined, function () {

                    reject( new Error( 'THREE.GLTFLoader: Couldn\'t load buffer "' + bufferDef.uri + '".' ) );

                } );

            } );

        }

        /**
         * Load a buffer view.
         * @param  {number} bufferViewIndex
         * @return {Promise<ArrayBuffer>}
         */
        loadBufferView( bufferViewIndex ) {

            const json = this.json;
            const bufferViewDef = json.bufferViews[ bufferViewIndex ];

            return this.getDependency( 'buffer', bufferViewDef.buffer ).then( function ( buffer ) {

                const byteLength = bufferViewDef.byteLength || 0;
                const byteOffset = bufferViewDef.byteOffset || 0;

                return buffer.slice( byteOffset, byteOffset + byteLength );

            } );

        }

        /**
         * Load an accessor.
         * @param  {number} accessorIndex
         * @return {Promise<THREE.BufferAttribute|THREE.InterleavedBufferAttribute>}
         */
        loadAccessor( accessorIndex ) {

            const json = this.json;
            const accessorDef = json.accessors[ accessorIndex ];

            if ( accessorDef.bufferView === undefined && accessorDef.sparse === undefined ) {

                // Ignore empty accessors, which may be used to declare runtime
                // information about attributes coming from another source (e.g. Draco
                // compression extension).
                return Promise.resolve( null );

            }

            const pendingBufferViews = [];

            if ( accessorDef.bufferView !== undefined ) {

                pendingBufferViews.push( this.getDependency( 'bufferView', accessorDef.bufferView ) );

            } else {

                pendingBufferViews.push( null );

            }

            if ( accessorDef.sparse !== undefined ) {

                pendingBufferViews.push( this.getDependency( 'bufferView', accessorDef.sparse.indices.bufferView ) );
                pendingBufferViews.push( this.getDependency( 'bufferView', accessorDef.sparse.values.bufferView ) );

            }

            return Promise.all( pendingBufferViews ).then( function ( bufferViews ) {

                const bufferView = bufferViews[ 0 ];

                const itemSize = WEBGL_TYPE_SIZES[ accessorDef.type ];
                const TypedArray = WEBGL_COMPONENT_TYPES[ accessorDef.componentType ];

                // For VEC3: itemSize is 3, elementBytes is 4, itemBytes is 12.
                const elementBytes = TypedArray.BYTES_PER_ELEMENT;
                const itemBytes = elementBytes * itemSize;
                const byteOffset = accessorDef.byteOffset || 0;
                const byteStride = accessorDef.bufferView !== undefined ? json.bufferViews[ accessorDef.bufferView ].byteStride : undefined;
                const normalized = accessorDef.normalized === true;
                let array, bufferAttribute;

                // The buffer is not interleaved if the stride is the item size in bytes.
                if ( byteStride && byteStride !== itemBytes ) {

                    // Each "slice" of the buffer, as defined by 'count' elements of 'byteStride' bytes, gets its own InterleavedBuffer
                    // This makes sure that IBA.count reflects accessor.count properly
                    const ibSlice = Math.floor( byteOffset / byteStride );
                    const ibCacheKey = 'InterleavedBuffer:' + accessorDef.bufferView + ':' + accessorDef.componentType + ':' + ibSlice + ':' + accessorDef.count;
                    let ib = parser.cache.get( ibCacheKey );

                    if ( ! ib ) {

                        array = new TypedArray( bufferView, ibSlice * byteStride, accessorDef.count * byteStride / elementBytes );

                        // Integer parameters to IB/IBA are in array elements, not bytes.
                        ib = new THREE.InterleavedBuffer( array, byteStride / elementBytes );

                        parser.cache.add( ibCacheKey, ib );

                    }

                    bufferAttribute = new THREE.InterleavedBufferAttribute( ib, itemSize, ( byteOffset % byteStride ) / elementBytes, normalized );

                } else {

                    if ( bufferView === null ) {

                        array = new TypedArray( accessorDef.count * itemSize );

                    } else {

                        array = new TypedArray( bufferView, byteOffset, accessorDef.count * itemSize );

                    }

                    bufferAttribute = new THREE.BufferAttribute( array, itemSize, normalized );

                }

                // https://github.com/KhronosGroup/glTF/blob/master/specification/2.0/README.md#sparse-accessors
                if ( accessorDef.sparse !== undefined ) {

                    const itemSizeIndices = WEBGL_TYPE_SIZES.SCALAR;
                    const TypedArrayIndices = WEBGL_COMPONENT_TYPES[ accessorDef.sparse.indices.componentType ];

                    const byteOffsetIndices = accessorDef.sparse.indices.byteOffset || 0;
                    const byteOffsetValues = accessorDef.sparse.values.byteOffset || 0;

                    const sparseIndices = new TypedArrayIndices( bufferViews[ 1 ], byteOffsetIndices, accessorDef.sparse.count * itemSizeIndices );
                    const sparseValues = new TypedArray( bufferViews[ 2 ], byteOffsetValues, accessorDef.sparse.count * itemSize );

                    if ( bufferView !== null ) {

                        // Avoid modifying the original ArrayBuffer, if the bufferView wasn't initialized with zeroes.
                        bufferAttribute = new THREE.BufferAttribute( bufferAttribute.array.slice(), bufferAttribute.itemSize, bufferAttribute.normalized );

                    }

                    for ( let i = 0, il = sparseIndices.length; i < il; i ++ ) {

                        const index = sparseIndices[ i ];

                        bufferAttribute.setX( index, sparseValues[ i * itemSize ] );
                        if ( itemSize >= 2 ) bufferAttribute.setY( index, sparseValues[ i * itemSize + 1 ] );
                        if ( itemSize >= 3 ) bufferAttribute.setZ( index, sparseValues[ i * itemSize + 2 ] );
                        if ( itemSize >= 4 ) bufferAttribute.setW( index, sparseValues[ i * itemSize + 3 ] );
                        if ( itemSize >= 5 ) throw new Error( 'THREE.GLTFLoader: Unsupported itemSize in sparse BufferAttribute.' );

                    }

                }

                return bufferAttribute;

            } );

        }

        /**
         * Load a texture.
         * @param  {number} textureIndex
         * @return {Promise<THREE.Texture>}
         */
        loadTexture( textureIndex ) {

            const json = this.json;
            const options = this.options;
            const textureDef = json.textures[ textureIndex ];

            const source = json.images[ textureDef.source ];

            let loader = options.manager.getHandler( source.uri );

            if ( loader !== null ) {

                return loader.load( source.uri ).then( function ( texture ) {

                    // If texture is already loaded, just return it.
                    // This can happen if the same texture is used by multiple primitives.
                    return texture;

                } );

            }

            const URL = window.URL || window.webkitURL;

            if ( source.uri === undefined && source.bufferView !== undefined ) {

                // Load from buffer view
                if ( source.mimeType === 'image/jpeg' || source.mimeType === 'image/png' || source.mimeType === 'image/webp' ) {

                    return this.getDependency( 'bufferView', source.bufferView ).then( function ( bufferView ) {

                        const blob = new Blob( [ bufferView ], { type: source.mimeType } );
                        source.uri = URL.createObjectURL( blob );

                        const texture = new THREE.TextureLoader().load( source.uri, function () {

                            URL.revokeObjectURL( source.uri );

                        } );

                        texture.flipY = false;

                        return texture;

                    } );

                } else {

                    console.warn( 'THREE.GLTFLoader: Image mime type "' + source.mimeType + '" not supported.' );
                    return Promise.resolve( null );

                }

            }

            if ( source.uri === undefined ) {

                console.warn( 'THREE.GLTFLoader: Image source is missing uri and bufferView.' );
                return Promise.resolve( null );

            }

            const isObjectURL = source.uri.indexOf( 'blob:' ) === 0;

            return new Promise( function ( resolve, reject ) {

                const onLoad = function ( texture ) {

                    // Clean up object URL, if needed.
                    if ( isObjectURL === true ) {

                        URL.revokeObjectURL( source.uri );

                    }

                    resolve( texture );

                };

                const onError = function () {

                    if ( isObjectURL === true ) {

                        URL.revokeObjectURL( source.uri );

                    }

                    reject( new Error( 'THREE.GLTFLoader: Couldn\'t load texture ' + source.uri ) );

                };

                const texture = new THREE.Texture();

                texture.image = new Image();

                texture.image.addEventListener( 'load', onLoad );
                texture.image.addEventListener( 'error', onError );

                texture.image.src = source.uri;

            } ).then( function ( texture ) {

                texture.flipY = false;

                if ( textureDef.name !== undefined ) texture.name = textureDef.name;

                assignExtrasToUserData( texture, textureDef );

                return texture;

            } );

        }

        /**
         * Load a camera.
         * @param  {number} cameraIndex
         * @return {Promise<THREE.Camera>}
         */
        loadCamera( cameraIndex ) {

            let camera;
            const json = this.json;
            const cameraDef = json.cameras[ cameraIndex ];
            const params = cameraDef[ cameraDef.type ];

            if ( ! params ) {

                console.warn( 'THREE.GLTFLoader: Missing camera parameters.' );
                return null;

            }

            if ( cameraDef.type === 'perspective' ) {

                camera = new THREE.PerspectiveCamera( THREE.MathUtils.radToDeg( params.yfov ), params.aspectRatio || 1, params.znear || 1, params.zfar || 2e6 );

            } else if ( cameraDef.type === 'orthographic' ) {

                camera = new THREE.OrthographicCamera( - params.xmag, params.xmag, params.ymag, - params.ymag, params.znear, params.zfar );

            } else {

                console.warn( 'THREE.GLTFLoader: Unexpected camera type: ' + cameraDef.type );
                return null;

            }

            if ( cameraDef.name !== undefined ) camera.name = cameraDef.name;

            assignExtrasToUserData( camera, cameraDef );

            return Promise.resolve( camera );

        }

        /**
         * Load a mesh.
         * @param  {number} meshIndex
         * @return {Promise<THREE.Group|THREE.Mesh|THREE.SkinnedMesh>}
         */
        loadMesh( meshIndex ) {

            const parser = this;
            const json = this.json;

            const meshDef = json.meshes[ meshIndex ];
            const primitives = meshDef.primitives;

            const pending = [];

            for ( let i = 0, il = primitives.length; i < il; i ++ ) {

                const material = primitives[ i ].material === undefined ?
                    createDefaultMaterial( this.cache ) :
                    this.getDependency( 'material', primitives[ i ].material );

                pending.push( material );

            }

            return Promise.all( pending ).then( function ( materials ) {

                const meshes = [];

                for ( let i = 0, il = primitives.length; i < il; i ++ ) {

                    const primitive = primitives[ i ];
                    const material = materials[ i ];

                    const geometry = parser.loadPrimitive( primitive );

                    let mesh;

                    if ( primitive.mode === WEBGL_CONSTANTS.TRIANGLES ||
                        primitive.mode === WEBGL_CONSTANTS.TRIANGLE_STRIP ||
                        primitive.mode === WEBGL_CONSTANTS.TRIANGLE_FAN ||
                        primitive.mode === undefined ) {

                        mesh = new THREE.Mesh( geometry, material );

                    } else if ( primitive.mode === WEBGL_CONSTANTS.LINES ) {

                        mesh = new THREE.LineSegments( geometry, material );

                    } else if ( primitive.mode === WEBGL_CONSTANTS.LINE_STRIP ) {

                        mesh = new THREE.Line( geometry, material );

                    } else if ( primitive.mode === WEBGL_CONSTANTS.LINE_LOOP ) {

                        mesh = new THREE.LineLoop( geometry, material );

                    } else if ( primitive.mode === WEBGL_CONSTANTS.POINTS ) {

                        mesh = new THREE.Points( geometry, material );

                    } else {

                        console.warn( 'THREE.GLTFLoader: Unexpected primitive mode:', primitive.mode );
                        mesh = new THREE.Mesh( geometry, material );

                    }

                    if ( meshDef.name !== undefined ) mesh.name = parser.createUniqueName( meshDef.name );

                    assignExtrasToUserData( mesh, meshDef );

                    if ( primitive.extensions ) addUnknownExtensionsToUserData( parser.extensions, mesh, primitive );

                    parser.associations.set( mesh, { type: 'meshes', index: meshIndex } );

                    meshes.push( mesh );

                }

                if ( meshes.length === 1 ) {

                    return meshes[ 0 ];

                }

                const group = new THREE.Group();

                for ( let i = 0, il = meshes.length; i < il; i ++ ) {

                    group.add( meshes[ i ] );

                }

                return group;

            } );

        }

        /**
         * Load a primitive.
         * @param  {GLTF.Primitive} primitive
         * @return {Promise<THREE.BufferGeometry>}
         */
        loadPrimitive( primitive ) {

            const parser = this;
            const extensions = this.extensions;
            const json = this.json;

            const geometry = new THREE.BufferGeometry();

            // Load geometry

            const primCacheKey = 'primitive:' + primitive.mode + ':' + JSON.stringify( primitive.attributes ) + ':' + primitive.indices;

            const cached = this.primitiveCache[ primCacheKey ];

            if ( cached ) {

                return Promise.resolve( cached.clone() );

            }

            const pending = [];

            if ( primitive.indices !== undefined && ! ( extensions[ EXTENSIONS.KHR_DRACO_MESH_COMPRESSION ] && primitive.extensions && primitive.extensions[ EXTENSIONS.KHR_DRACO_MESH_COMPRESSION ] ) ) {

                pending.push( parser.getDependency( 'accessor', primitive.indices ).then( function ( accessor ) {

                    geometry.setIndex( accessor );

                } ) );

            }

            for ( const attributeName in primitive.attributes ) {

                pending.push( parser.getDependency( 'accessor', primitive.attributes[ attributeName ] ).then( function ( accessor ) {

                    switch ( attributeName ) {

                        case 'POSITION':
                            geometry.setAttribute( 'position', accessor );
                            break;

                        case 'NORMAL':
                            geometry.setAttribute( 'normal', accessor );
                            break;

                        case 'TANGENT':
                            geometry.setAttribute( 'tangent', accessor );
                            break;

                        case 'TEXCOORD_0':
                            geometry.setAttribute( 'uv', accessor );
                            break;

                        case 'TEXCOORD_1':
                            geometry.setAttribute( 'uv2', accessor );
                            break;

                        case 'COLOR_0':
                            geometry.setAttribute( 'color', accessor );
                            break;

                        case 'WEIGHTS_0':
                            geometry.setAttribute( 'skinWeight', accessor );
                            break;

                        case 'JOINTS_0':
                            geometry.setAttribute( 'skinIndex', accessor );
                            break;

                        default:
                            console.warn( 'THREE.GLTFLoader: Unexpected attribute name:', attributeName );
                            break;

                    }

                } ) );

            }

            if ( primitive.mode === WEBGL_CONSTANTS.TRIANGLE_STRIP ) {

                geometry.setIndex( createTriangleStripIndex( geometry.getAttribute( 'position' ).count ) );

            } else if ( primitive.mode === WEBGL_CONSTANTS.TRIANGLE_FAN ) {

                geometry.setIndex( createTriangleFanIndex( geometry.getAttribute( 'position' ).count ) );

            }

            // Load morph targets

            if ( primitive.targets !== undefined ) {

                const pendingAccessors = [];

                for ( let i = 0, il = primitive.targets.length; i < il; i ++ ) {

                    const target = primitive.targets[ i ];

                    for ( const attributeName in target ) {

                        pendingAccessors.push( parser.getDependency( 'accessor', target[ attributeName ] ) );

                    }

                }

                Promise.all( pendingAccessors ).then( function ( accessors ) {

                    let targetIndex = 0;

                    for ( let i = 0, il = primitive.targets.length; i < il; i ++ ) {

                        const target = primitive.targets[ i ];
                        const targetGeometry = geometry;

                        for ( const attributeName in target ) {

                            const accessor = accessors[ targetIndex ++ ];

                            switch ( attributeName ) {

                                case 'POSITION':
                                    targetGeometry.setAttribute( 'morphTarget' + i, accessor );
                                    break;

                                case 'NORMAL':
                                    targetGeometry.setAttribute( 'morphNormal' + i, accessor );
                                    break;

                                case 'TANGENT':
                                    targetGeometry.setAttribute( 'morphTangent' + i, accessor );
                                    break;

                            }

                        }

                    }

                } );

            }

            // Load extensions

            if ( primitive.extensions ) {

                for ( const name in primitive.extensions ) {

                    const extension = extensions[ name ];

                    if ( extension && extension.loadPrimitive ) {

                        return extension.loadPrimitive( parser, primitive ).then( function ( primitiveGeometry ) {

                            return primitiveGeometry;

                        } );

                    }

                }

            }

            return Promise.all( pending ).then( function () {

                // Cache this geometry
                parser.primitiveCache[ primCacheKey ] = geometry;

                return geometry;

            } );

        }

        /**
         * Load a material.
         * @param  {number} materialIndex
         * @return {Promise<THREE.Material>}
         */
        loadMaterial( materialIndex ) {

            const parser = this;
            const json = this.json;
            const extensions = this.extensions;
            const materialDef = json.materials[ materialIndex ];

            let materialType;
            const materialParams = {};
            const materialExtensions = materialDef.extensions || {};

            const pending = [];

            if ( materialExtensions[ EXTENSIONS.KHR_MATERIALS_PBR_SPECULAR_GLOSSINESS ] ) {

                materialType = THREE.ShaderMaterial;
                console.warn( 'THREE.GLTFLoader: KHR_materials_pbrSpecularGlossiness extension is not currently supported.' );

            } else if ( materialExtensions[ EXTENSIONS.KHR_MATERIALS_UNLIT ] ) {

                materialType = THREE.MeshBasicMaterial;

                const extension = materialExtensions[ EXTENSIONS.KHR_MATERIALS_UNLIT ];
                const unlitValues = extension || {};

                if ( unlitValues.doubleSided !== undefined ) {

                    materialParams.side = unlitValues.doubleSided ? THREE.DoubleSide : THREE.FrontSide;

                }

            } else {

                // Default to MeshStandardMaterial
                materialType = THREE.MeshStandardMaterial;

                if ( materialDef.doubleSided === true ) {

                    materialParams.side = THREE.DoubleSide;

                }

                const metallicRoughness = materialDef.pbrMetallicRoughness || {};

                materialParams.color = new THREE.Color( 1.0, 1.0, 1.0 );
                materialParams.opacity = 1.0;

                if ( Array.isArray( metallicRoughness.baseColorFactor ) ) {

                    const array = metallicRoughness.baseColorFactor;

                    materialParams.color.fromArray( array );
                    materialParams.opacity = array[ 3 ];

                }

                if ( metallicRoughness.baseColorTexture !== undefined ) {

                    pending.push( parser.assignTexture( materialParams, 'map', metallicRoughness.baseColorTexture ) );

                }

                materialParams.metalness = metallicRoughness.metallicFactor !== undefined ? metallicRoughness.metallicFactor : 1.0;
                materialParams.roughness = metallicRoughness.roughnessFactor !== undefined ? metallicRoughness.roughnessFactor : 1.0;

                if ( metallicRoughness.metallicRoughnessTexture !== undefined ) {

                    pending.push( parser.assignTexture( materialParams, 'metalnessMap', metallicRoughness.metallicRoughnessTexture ) );
                    pending.push( parser.assignTexture( materialParams, 'roughnessMap', metallicRoughness.metallicRoughnessTexture ) );

                }

            }

            if ( materialDef.normalTexture !== undefined && materialType !== THREE.MeshBasicMaterial ) {

                pending.push( parser.assignTexture( materialParams, 'normalMap', materialDef.normalTexture ) );

                if ( materialDef.normalTexture.scale !== undefined ) {

                    const scale = materialDef.normalTexture.scale;

                    materialParams.normalScale = new THREE.Vector2( scale, scale );

                }

            }

            if ( materialDef.occlusionTexture !== undefined && materialType !== THREE.MeshBasicMaterial ) {

                pending.push( parser.assignTexture( materialParams, 'aoMap', materialDef.occlusionTexture ) );

                if ( materialDef.occlusionTexture.strength !== undefined ) {

                    materialParams.aoMapIntensity = materialDef.occlusionTexture.strength;

                }

            }

            if ( materialDef.emissiveFactor !== undefined && materialType !== THREE.MeshBasicMaterial ) {

                materialParams.emissive = new THREE.Color().fromArray( materialDef.emissiveFactor );

            }

            if ( materialDef.emissiveTexture !== undefined && materialType !== THREE.MeshBasicMaterial ) {

                pending.push( parser.assignTexture( materialParams, 'emissiveMap', materialDef.emissiveTexture ) );

            }

            if ( materialDef.alphaMode !== undefined ) {

                if ( materialDef.alphaMode === 'BLEND' ) {

                    materialParams.transparent = true;

                } else if ( materialDef.alphaMode === 'MASK' ) {

                    materialParams.transparent = true;
                    materialParams.alphaTest = materialDef.alphaCutoff !== undefined ? materialDef.alphaCutoff : 0.5;

                }

            }

            if ( materialDef.extensions ) {

                for ( const name in materialDef.extensions ) {

                    const extension = extensions[ name ];

                    if ( extension && extension.extendMaterialParams ) {

                        pending.push( extension.extendMaterialParams( materialIndex, materialParams ) );

                    }

                }

            }

            return Promise.all( pending ).then( function () {

                const material = new materialType( materialParams );

                if ( materialDef.name !== undefined ) material.name = materialDef.name;

                assignExtrasToUserData( material, materialDef );

                // Base material parameters should be applied first, then extensions.
                // This is particularly important for the clearcoat extension, which
                // expects a PhysicalMaterial as base.
                if ( materialDef.extensions ) {

                    for ( const name in materialDef.extensions ) {

                        const extension = extensions[ name ];

                        if ( extension && extension.createMaterial ) {

                            material = extension.createMaterial( parser, materialIndex, material );

                        }

                    }

                }

                // Wait for any textures to load, then apply filters and wrap modes.
                return new Promise( function ( resolve ) {

                    const textures = materialParams;

                    for ( const key in textures ) {

                        const texture = textures[ key ];

                        if ( ! texture ) continue;

                        if ( texture.isTexture ) {

                            texture.wrapS = texture.wrapT = THREE.RepeatWrapping;

                            if ( key === 'map' || key === 'emissiveMap' ) {

                                texture.encoding = THREE.sRGBEncoding;

                            }

                        }

                    }

                    resolve( material );

                } );

            } );

        }

        /**
         * @param {Object} materialParams
         * @param {string} mapName
         * @param {Object} mapDef
         * @return {Promise}
         */
        assignTexture( materialParams, mapName, mapDef ) {

            const parser = this;

            return this.getDependency( 'texture', mapDef.index ).then( function ( texture ) {

                if ( ! texture ) return;

                materialParams[ mapName ] = texture;

                // Returns a promise that resolves when the texture is loaded.
                return new Promise( function ( resolve ) {

                    if ( texture.image ) {

                        resolve();

                    } else {

                        texture.addEventListener( 'load', resolve );

                    }

                } );

            } );

        }

        /**
         * @param {number} nodeIndex
         * @param {Object} skin
         * @return {Promise<THREE.SkinnedMesh>}
         */
        loadSkin( nodeIndex, skin ) {

            const parser = this;

            return this.getDependency( 'node', nodeIndex ).then( function ( node ) {

                const pending = [];

                if ( skin.inverseBindMatrices !== undefined ) {

                    pending.push( parser.getDependency( 'accessor', skin.inverseBindMatrices ) );

                }

                pending.push( parser.getMultiDependencies( 'node' ) );

                return Promise.all( pending ).then( function ( results ) {

                    const inverseBindMatrices = results[ 0 ];
                    const nodeMap = results[ 1 ];

                    const bones = [];
                    const boneInverses = [];

                    for ( let i = 0, il = skin.joints.length; i < il; i ++ ) {

                        const jointIndex = skin.joints[ i ];
                        const jointNode = nodeMap[ jointIndex ];

                        if ( jointNode ) {

                            bones.push( jointNode );

                            if ( inverseBindMatrices !== undefined ) {

                                boneInverses.push( new THREE.Matrix4().fromArray( inverseBindMatrices.array, i * 16 ) );

                            } else {

                                boneInverses.push( new THREE.Matrix4() );

                            }

                        } else {

                            console.warn( 'THREE.GLTFLoader: Joint "%s" could not be found.', jointIndex );

                        }

                    }

                    if ( node.isSkinnedMesh ) {

                        node.bind( new THREE.Skeleton( bones, boneInverses ), node.matrixWorld );

                    } else {

                        console.warn( 'THREE.GLTFLoader: Skin loaded for non-SkinnedMesh node.' );

                    }

                    return node;

                } );

            } );

        }

        /**
         * Create a unique name for a node. If the node already has a name,
         * append a number to it to make it unique.
         * @param  {string} originalName
         * @return {string}
         */
        createUniqueName( originalName ) {

            let name = originalName;
            let counter = 0;

            while ( this.nodeCache[ name ] !== undefined ) {

                name = originalName + '_' + ( ++ counter );

            }

            this.nodeCache[ name ] = true;

            return name;

        }

        /**
         * Specification: https://github.com/KhronosGroup/glTF/blob/master/specification/2.0/README.md#images
         * @param {number} textureIndex
         * @param {Object} source
         * @param {THREE.Loader} loader
         * @return {Promise<THREE.Texture>}
         */
        loadTextureImage( textureIndex, source, loader ) {

            const parser = this;
            const options = this.options;

            if ( source.uri !== undefined ) {

                return loader.load( resolveURL( source.uri, options.path ) ).then( function ( texture ) {

                    texture.flipY = false;

                    if ( source.name ) texture.name = source.name;

                    assignExtrasToUserData( texture, source );

                    return texture;

                } );

            }

            if ( source.bufferView !== undefined ) {

                return parser.getDependency( 'bufferView', source.bufferView ).then( function ( bufferView ) {

                    const blob = new Blob( [ bufferView ], { type: source.mimeType } );
                    const url = URL.createObjectURL( blob );

                    return loader.load( url ).then( function ( texture ) {

                        URL.revokeObjectURL( url );

                        texture.flipY = false;

                        if ( source.name ) texture.name = source.name;

                        assignExtrasToUserData( texture, source );

                        return texture;

                    } );

                } );

            }

            return Promise.resolve( null );

        }

        /**
         * Specification: https://github.com/KhronosGroup/glTF/blob/master/specification/2.0/README.md#buffers-and-buffer-views
         * @param {number} bufferIndex
         * @return {Promise<ArrayBuffer>}
         */
        loadBuffer( bufferIndex ) {

            const parser = this;
            const json = parser.json;
            const options = parser.options;

            const bufferDef = json.buffers[ bufferIndex ];

            if ( bufferDef.type && bufferDef.type !== 'arraybuffer' ) {

                throw new Error( 'THREE.GLTFLoader: ' + bufferDef.type + ' buffer type is not supported.' );

            }

            // If present, GLB container is required to be the first buffer.
            if ( bufferDef.uri === undefined && bufferIndex === 0 ) {

                return Promise.resolve( parser.extensions[ EXTENSIONS.KHR_BINARY_GLTF ].body );

            }

            return new Promise( function ( resolve, reject ) {

                const loader = new THREE.FileLoader( options.manager );

                loader.setResponseType( 'arraybuffer' );
                loader.setRequestHeader( options.requestHeader );
                loader.setWithCredentials( options.withCredentials );

                loader.load( resolveURL( bufferDef.uri, options.path ), resolve, undefined, function () {

                    reject( new Error( 'THREE.GLTFLoader: Couldn\'t load buffer "' + bufferDef.uri + '".' ) );

                } );

            } );

        }

        /**
         * Specification: https://github.com/KhronosGroup/glTF/blob/master/specification/2.0/README.md#buffers-and-buffer-views
         * @param {number} bufferViewIndex
         * @return {Promise<ArrayBuffer>}
         */
        loadBufferView( bufferViewIndex ) {

            const parser = this;
            const json = parser.json;

            const bufferViewDef = json.bufferViews[ bufferViewIndex ];

            return parser.getDependency( 'buffer', bufferViewDef.buffer ).then( function ( buffer ) {

                const byteLength = bufferViewDef.byteLength || 0;
                const byteOffset = bufferViewDef.byteOffset || 0;

                return buffer.slice( byteOffset, byteOffset + byteLength );

            } );

        }

        /**
         * Specification: https://github.com/KhronosGroup/glTF/blob/master/specification/2.0/README.md#accessors
         * @param {number} accessorIndex
         * @return {Promise<THREE.BufferAttribute|THREE.InterleavedBufferAttribute>}
         */
        loadAccessor( accessorIndex ) {

            const parser = this;
            const json = parser.json;

            const accessorDef = json.accessors[ accessorIndex ];

            if ( accessorDef.bufferView === undefined && accessorDef.sparse === undefined ) {

                // Ignore empty accessors, which may be used to declare runtime
                // information about attributes coming from another source (e.g. Draco
                // compression extension).
                return Promise.resolve( null );

            }

            const pendingBufferViews = [];

            if ( accessorDef.bufferView !== undefined ) {

                pendingBufferViews.push( parser.getDependency( 'bufferView', accessorDef.bufferView ) );

            } else {

                pendingBufferViews.push( null );

            }

            if ( accessorDef.sparse !== undefined ) {

                pendingBufferViews.push( parser.getDependency( 'bufferView', accessorDef.sparse.indices.bufferView ) );
                pendingBufferViews.push( parser.getDependency( 'bufferView', accessorDef.sparse.values.bufferView ) );

            }

            return Promise.all( pendingBufferViews ).then( function ( bufferViews ) {

                const bufferView = bufferViews[ 0 ];

                const itemSize = WEBGL_TYPE_SIZES[ accessorDef.type ];
                const TypedArray = WEBGL_COMPONENT_TYPES[ accessorDef.componentType ];

                // For VEC3: itemSize is 3, elementBytes is 4, itemBytes is 12.
                const elementBytes = TypedArray.BYTES_PER_ELEMENT;
                const itemBytes = elementBytes * itemSize;
                const byteOffset = accessorDef.byteOffset || 0;
                const byteStride = accessorDef.bufferView !== undefined ? json.bufferViews[ accessorDef.bufferView ].byteStride : undefined;
                const normalized = accessorDef.normalized === true;
                let array, bufferAttribute;

                // The buffer is not interleaved if the stride is the item size in bytes.
                if ( byteStride && byteStride !== itemBytes ) {

                    // Each "slice" of the buffer, as defined by 'count' elements of 'byteStride' bytes, gets its own InterleavedBuffer
                    // This makes sure that IBA.count reflects accessor.count properly
                    const ibSlice = Math.floor( byteOffset / byteStride );
                    const ibCacheKey = 'InterleavedBuffer:' + accessorDef.bufferView + ':' + accessorDef.componentType + ':' + ibSlice + ':' + accessorDef.count;
                    let ib = parser.cache.get( ibCacheKey );

                    if ( ! ib ) {

                        array = new TypedArray( bufferView, ibSlice * byteStride, accessorDef.count * byteStride / elementBytes );

                        // Integer parameters to IB/IBA are in array elements, not bytes.
                        ib = new THREE.InterleavedBuffer( array, byteStride / elementBytes );

                        parser.cache.add( ibCacheKey, ib );

                    }

                    bufferAttribute = new THREE.InterleavedBufferAttribute( ib, itemSize, ( byteOffset % byteStride ) / elementBytes, normalized );

                } else {

                    if ( bufferView === null ) {

                        array = new TypedArray( accessorDef.count * itemSize );

                    } else {

                        array = new TypedArray( bufferView, byteOffset, accessorDef.count * itemSize );

                    }

                    bufferAttribute = new THREE.BufferAttribute( array, itemSize, normalized );

                }

                // https://github.com/KhronosGroup/glTF/blob/master/specification/2.0/README.md#sparse-accessors
                if ( accessorDef.sparse !== undefined ) {

                    const itemSizeIndices = WEBGL_TYPE_SIZES.SCALAR;
                    const TypedArrayIndices = WEBGL_COMPONENT_TYPES[ accessorDef.sparse.indices.componentType ];

                    const byteOffsetIndices = accessorDef.sparse.indices.byteOffset || 0;
                    const byteOffsetValues = accessorDef.sparse.values.byteOffset || 0;

                    const sparseIndices = new TypedArrayIndices( bufferViews[ 1 ], byteOffsetIndices, accessorDef.sparse.count * itemSizeIndices );
                    const sparseValues = new TypedArray( bufferViews[ 2 ], byteOffsetValues, accessorDef.sparse.count * itemSize );

                    if ( bufferView !== null ) {

                        // Avoid modifying the original ArrayBuffer, if the bufferView wasn't initialized with zeroes.
                        bufferAttribute = new THREE.BufferAttribute( bufferAttribute.array.slice(), bufferAttribute.itemSize, bufferAttribute.normalized );

                    }

                    for ( let i = 0, il = sparseIndices.length; i < il; i ++ ) {

                        const index = sparseIndices[ i ];

                        bufferAttribute.setX( index, sparseValues[ i * itemSize ] );
                        if ( itemSize >= 2 ) bufferAttribute.setY( index, sparseValues[ i * itemSize + 1 ] );
                        if ( itemSize >= 3 ) bufferAttribute.setZ( index, sparseValues[ i * itemSize + 2 ] );
                        if ( itemSize >= 4 ) bufferAttribute.setW( index, sparseValues[ i * itemSize + 3 ] );
                        if ( itemSize >= 5 ) throw new Error( 'THREE.GLTFLoader: Unsupported itemSize in sparse BufferAttribute.' );

                    }

                }

                return bufferAttribute;

            } );

        }

        /**
         * Specification: https://github.com/KhronosGroup/glTF/blob/master/specification/2.0/README.md#images
         * @param {number} imageIndex
         * @return {Promise<THREE.Texture>}
         */
        loadImage( imageIndex ) {

            const parser = this;
            const json = parser.json;
            const options = parser.options;

            const imageDef = json.images[ imageIndex ];

            const loader = options.manager.getHandler( imageDef.uri );

            if ( loader !== null ) {

                return loader.load( imageDef.uri ).then( function ( texture ) {

                    // If texture is already loaded, just return it.
                    // This can happen if the same texture is used by multiple primitives.
                    return texture;

                } );

            }

            const URL = window.URL || window.webkitURL;

            if ( imageDef.uri === undefined && imageDef.bufferView !== undefined ) {

                // Load from buffer view
                if ( imageDef.mimeType === 'image/jpeg' || imageDef.mimeType === 'image/png' || imageDef.mimeType === 'image/webp' ) {

                    return parser.getDependency( 'bufferView', imageDef.bufferView ).then( function ( bufferView ) {

                        const blob = new Blob( [ bufferView ], { type: imageDef.mimeType } );
                        const url = URL.createObjectURL( blob );

                        return new Promise( function ( resolve, reject ) {

                            const image = new Image();

                            image.addEventListener( 'load', function () {

                                URL.revokeObjectURL( url );
                                resolve( image );

                            } );

                            image.addEventListener( 'error', function () {

                                URL.revokeObjectURL( url );
                                reject( new Error( 'THREE.GLTFLoader: Couldn\'t load image' ) );

                            } );

                            image.src = url;

                        } ).then( function ( image ) {

                            const texture = new THREE.Texture( image );
                            texture.flipY = false;

                            if ( imageDef.name ) texture.name = imageDef.name;

                            assignExtrasToUserData( texture, imageDef );

                            return texture;

                        } );

                    } );

                } else {

                    console.warn( 'THREE.GLTFLoader: Image mime type "' + imageDef.mimeType + '" not supported.' );
                    return Promise.resolve( null );

                }

            }

            if ( imageDef.uri === undefined ) {

                console.warn( 'THREE.GLTFLoader: Image source is missing uri and bufferView.' );
                return Promise.resolve( null );

            }

            const isObjectURL = imageDef.uri.indexOf( 'blob:' ) === 0;

            return new Promise( function ( resolve, reject ) {

                const image = new Image();

                image.addEventListener( 'load', function () {

                    if ( isObjectURL ) {

                        URL.revokeObjectURL( imageDef.uri );

                    }

                    resolve( image );

                } );

                image.addEventListener( 'error', function () {

                    if ( isObjectURL ) {

                        URL.revokeObjectURL( imageDef.uri );

                    }

                    reject( new Error( 'THREE.GLTFLoader: Couldn\'t load image ' + imageDef.uri ) );

                } );

                image.src = imageDef.uri;

            } ).then( function ( image ) {

                const texture = new THREE.Texture( image );
                texture.flipY = false;

                if ( imageDef.name ) texture.name = imageDef.name;

                assignExtrasToUserData( texture, imageDef );

                return texture;

            } );

        }

        /**
         * Specification: https://github.com/KhronosGroup/glTF/blob/master/specification/2.0/README.md#skins
         * @param {number} skinIndex
         * @return {Promise<Object>}
         */
        loadSkin( skinIndex ) {

            const parser = this;
            const json = parser.json;

            const skinDef = json.skins[ skinIndex ];

            const skinEntry = { joints: skinDef.joints };

            if ( skinDef.inverseBindMatrices === undefined ) {

                return Promise.resolve( skinEntry );

            }

            return parser.getDependency( 'accessor', skinDef.inverseBindMatrices ).then( function ( accessor ) {

                skinEntry.inverseBindMatrices = accessor;

                return skinEntry;

            } );

        }

        /**
         * Specification: https://github.com/KhronosGroup/glTF/blob/master/specification/2.0/README.md#animations
         * @param {number} animationIndex
         * @return {Promise<THREE.AnimationClip>}
         */
        loadAnimation( animationIndex ) {

            const parser = this;
            const json = parser.json;

            const animationDef = json.animations[ animationIndex ];

            const pending = [];

            for ( let i = 0, il = animationDef.channels.length; i < il; i ++ ) {

                const channel = animationDef.channels[ i ];
                const sampler = animationDef.samplers[ channel.sampler ];

                if ( channel.target.node === undefined ) continue;

                const input = parser.getDependency( 'accessor', sampler.input );
                const output = parser.getDependency( 'accessor', sampler.output );
                const target = parser.getDependency( 'node', channel.target.node );

                pending.push( Promise.all( [ input, output, target ] ) );

            }

            return Promise.all( pending ).then( function ( results ) {

                const tracks = [];

                for ( let i = 0, il = results.length; i < il; i ++ ) {

                    const result = results[ i ];
                    const input = result[ 0 ];
                    const output = result[ 1 ];
                    const target = result[ 2 ];

                    if ( input === null || output === null || target === null ) continue;

                    const interpolation = sampler.interpolation !== undefined ? INTERPOLATION[ sampler.interpolation ] : THREE.InterpolateLinear;

                    const targetName = channel.target.path;

                    let track;

                    if ( PATH_PROPERTIES[ targetName ] === 'morphTargetInfluences' ) {

                        const mesh = target;
                        const weights = [];

                        for ( let j = 0, jl = output.array.length; j < jl; j ++ ) {

                            weights.push( output.array[ j ] );

                        }

                        track = new THREE.NumberKeyframeTrack(
                            targetName,
                            input.array,
                            weights,
                            interpolation
                        );

                    } else {

                        track = new THREE.KeyframeTrack(
                            targetName,
                            input.array,
                            output.array,
                            interpolation
                        );

                    }

                    // Override interpolation with custom factory method.
                    if ( sampler.interpolation === 'CUBICSPLINE' ) {

                        if ( PATH_PROPERTIES[ targetName ] === 'quaternion' ) {

                            track.createInterpolant = function ( result ) {

                                return new GLTFCubicSplineQuaternionInterpolant( this.times, this.values, this.getValueSize(), result );

                            };

                        } else {

                            track.createInterpolant = function ( result ) {

                                return new GLTFCubicSplineInterpolant( this.times, this.values, this.getValueSize(), result );

                            };

                        }

                        track.createInterpolant.isInterpolantFactoryMethod = true;

                    }

                    tracks.push( track );

                }

                if ( tracks.length === 0 ) return null;

                const animation = new THREE.AnimationClip( animationDef.name, undefined, tracks );
                animation.uuid = animationDef.uuid !== undefined ? animationDef.uuid : THREE.MathUtils.generateUUID();

                assignExtrasToUserData( animation, animationDef );

                return animation;

            } );

        }

        /**
         * Specification: https://github.com/KhronosGroup/glTF/tree/master/specification/2.0#nodes-and-hierarchy
         * @param {number} nodeIndex
         * @return {Promise<THREE.Object3D>}
         */
        loadNode( nodeIndex ) {

            const parser = this;
            const json = parser.json;
            const extensions = parser.extensions;
            const options = parser.options;

            const nodeDef = json.nodes[ nodeIndex ];

            return ( function () {

                const pending = [];

                if ( nodeDef.mesh !== undefined ) {

                    pending.push( parser.getDependency( 'mesh', nodeDef.mesh ).then( function ( mesh ) {

                        const node = mesh.clone();

                        // .isMesh is not set on the group, but should be set on children
                        if ( node.isGroup ) {

                            for ( let i = 0; i < node.children.length; i ++ ) {

                                const child = node.children[ i ];

                                if ( child.isMesh ) child.isMesh = true;

                            }

                        }

                        return node;

                    } ) );

                }

                if ( nodeDef.camera !== undefined ) {

                    pending.push( parser.getDependency( 'camera', nodeDef.camera ).then( function ( camera ) {

                        return camera.clone();

                    } ) );

                }

                if ( nodeDef.extensions
                    && nodeDef.extensions[ EXTENSIONS.KHR_LIGHTS_PUNCTUAL ]
                    && nodeDef.extensions[ EXTENSIONS.KHR_LIGHTS_PUNCTUAL ].light !== undefined ) {

                    pending.push( parser.getDependency( 'light', nodeDef.extensions[ EXTENSIONS.KHR_LIGHTS_PUNCTUAL ].light ).then( function ( light ) {

                        return light.clone();

                    } ) );

                }

                return Promise.all( pending );

            } )().then( function ( objects ) {

                let node;

                // .isBone isn't in glTF spec. See .markDefs
                if ( nodeDef.isBone === true ) {

                    node = new THREE.Bone();

                } else if ( objects.length > 1 ) {

                    node = new THREE.Group();

                } else if ( objects.length === 1 ) {

                    node = objects[ 0 ];

                } else {

                    node = new THREE.Object3D();

                }

                if ( node !== objects[ 0 ] ) {

                    for ( let i = 0; i < objects.length; i ++ ) {

                        node.add( objects[ i ] );

                    }

                }

                if ( nodeDef.name !== undefined ) {

                    node.name = parser.createUniqueName( nodeDef.name );

                }

                assignExtrasToUserData( node, nodeDef );

                if ( nodeDef.extensions ) addUnknownExtensionsToUserData( extensions, node, nodeDef );

                if ( nodeDef.matrix !== undefined ) {

                    const matrix = new THREE.Matrix4();
                    matrix.fromArray( nodeDef.matrix );
                    node.applyMatrix4( matrix );

                } else {

                    if ( nodeDef.translation !== undefined ) {

                        node.position.fromArray( nodeDef.translation );

                    }

                    if ( nodeDef.rotation !== undefined ) {

                        node.quaternion.fromArray( nodeDef.rotation );

                    }

                    if ( nodeDef.scale !== undefined ) {

                        node.scale.fromArray( nodeDef.scale );

                    }

                }

                parser.associations.set( node, { type: 'nodes', index: nodeIndex } );

                return node;

            } );

        }

        /**
         * Specification: https://github.com/KhronosGroup/glTF/tree/master/specification/2.0#scenes
         * @param {number} sceneIndex
         * @return {Promise<THREE.Group>}
         */
        loadScene( sceneIndex ) {

            const parser = this;
            const json = parser.json;

            const sceneDef = json.scenes[ sceneIndex ];
            const scene = new THREE.Group();
            if ( sceneDef.name !== undefined ) scene.name = parser.createUniqueName( sceneDef.name );

            assignExtrasToUserData( scene, sceneDef );

            const nodeIds = sceneDef.nodes || [];

            const pending = [];

            for ( let i = 0, il = nodeIds.length; i < il; i ++ ) {

                pending.push( parser.getDependency( 'node', nodeIds[ i ] ) );

            }

            return Promise.all( pending ).then( function ( nodes ) {

                for ( let i = 0, il = nodes.length; i < il; i ++ ) {

                    scene.add( nodes[ i ] );

                }

                return scene;

            } );

        }

    }

    /* UTILITY FUNCTIONS */

    function createTriangleStripIndex( vertexCount ) {

        const indices = [];

        for ( let i = 0; i < vertexCount - 2; i ++ ) {

            if ( i % 2 === 0 ) {

                indices.push( i, i + 1, i + 2 );

            } else {

                indices.push( i + 1, i, i + 2 );

            }

        }

        return new THREE.Uint16BufferAttribute( indices, 1 );

    }

    function createTriangleFanIndex( vertexCount ) {

        const indices = [];

        for ( let i = 1; i < vertexCount - 1; i ++ ) {

            indices.push( 0, i, i + 1 );

        }

        return new THREE.Uint16BufferAttribute( indices, 1 );

    }

    /* BINARY EXTENSION */

    const BINARY_EXTENSION_HEADER_MAGIC = 'glTF';
    const BINARY_EXTENSION_HEADER_LENGTH = 12;
    const BINARY_EXTENSION_CHUNK_TYPES = { JSON: 0x4E4F534A, BIN: 0x004E4942 };

    class GLTFBinaryExtension {

        constructor( data ) {

            this.name = EXTENSIONS.KHR_BINARY_GLTF;
            this.content = null;
            this.body = null;

            const headerView = new DataView( data, 0, BINARY_EXTENSION_HEADER_LENGTH );

            this.header = {
                magic: THREE.LoaderUtils.decodeText( new Uint8Array( data.slice( 0, 4 ) ) ),
                version: headerView.getUint32( 4, true ),
                length: headerView.getUint32( 8, true )
            };

            if ( this.header.magic !== BINARY_EXTENSION_HEADER_MAGIC ) {

                throw new Error( 'THREE.GLTFLoader: Unsupported glTF-Binary header.' );

            } else if ( this.header.version < 2.0 ) {

                throw new Error( 'THREE.GLTFLoader: Legacy binary file detected.' );

            }

            const chunkContentsLength = this.header.length - BINARY_EXTENSION_HEADER_LENGTH;
            const chunkView = new DataView( data, BINARY_EXTENSION_HEADER_LENGTH );
            let chunkIndex = 0;

            while ( chunkIndex < chunkContentsLength ) {

                const chunkLength = chunkView.getUint32( chunkIndex, true );
                chunkIndex += 4;

                const chunkType = chunkView.getUint32( chunkIndex, true );
                chunkIndex += 4;

                const chunkData = new Uint8Array( data, BINARY_EXTENSION_HEADER_LENGTH + chunkIndex, chunkLength );

                chunkIndex += chunkLength;

                if ( chunkType === BINARY_EXTENSION_CHUNK_TYPES.JSON ) {

                    const content = THREE.LoaderUtils.decodeText( chunkData );
                    this.content = JSON.parse( content );

                } else if ( chunkType === BINARY_EXTENSION_CHUNK_TYPES.BIN ) {

                    this.body = chunkData;

                }

            }

            if ( this.content === null ) {

                throw new Error( 'THREE.GLTFLoader: JSON content not found.' );

            }

        }

    }

    /* TEXTURE TRANSFORM EXTENSION */

    class GLTFTextureTransformExtension {

        constructor( parser ) {

            this.parser = parser;
            this.name = EXTENSIONS.KHR_TEXTURE_TRANSFORM;

        }

        extendMaterialParams( materialIndex, materialParams ) {

            const parser = this.parser;
            const materialDef = parser.json.materials[ materialIndex ];

            if ( ! materialDef.extensions || ! materialDef.extensions[ this.name ] ) {

                return Promise.resolve();

            }

            const pending = [];

            const extension = materialDef.extensions[ this.name ];

            if ( extension.offset !== undefined ) {

                materialParams.offset = new THREE.Vector2().fromArray( extension.offset );

            }

            if ( extension.rotation !== undefined ) {

                materialParams.rotation = extension.rotation;

            }

            if ( extension.scale !== undefined ) {

                materialParams.repeat = new THREE.Vector2().fromArray( extension.scale );

            }

            if ( extension.texCoord !== undefined ) {

                console.warn( 'THREE.GLTFLoader: Custom UV sets in "' + this.name + '" extension not yet supported.' );

            }

            return Promise.all( pending );

        }

    }

    /* MESH QUANTIZATION EXTENSION */

    class GLTFMeshQuantizationExtension {

        constructor( parser ) {

            this.parser = parser;
            this.name = EXTENSIONS.KHR_MESH_QUANTIZATION;

        }

    }

    // Export

    THREE.GLTFLoader = GLTFLoader;

} )();